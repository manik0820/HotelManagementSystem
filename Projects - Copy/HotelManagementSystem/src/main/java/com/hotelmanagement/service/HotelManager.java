package com.hotelmanagement.service;

import com.hotelmanagement.model.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HotelManager {
    private List<Room> rooms;
    private Map<Integer, Booking> currentBookings;
    private List<Booking> bookingHistory;
    private List<Bill> billHistory;
    private int bookingCounter;

    private static final double EXTRA_PERSON_CHARGE_PER_NIGHT = 800.0;

    public HotelManager() {
        this.rooms = new ArrayList<>();
        this.currentBookings = new HashMap<>();
        this.bookingHistory = new ArrayList<>();
        this.billHistory = new ArrayList<>();
        this.bookingCounter = 1000;
        loadData();
    }

    private void loadData() {
        HotelData data = DataManager.loadData();
        if (data != null) {
            this.rooms = data.getRooms() != null ? data.getRooms() : new ArrayList<>();
            this.currentBookings = data.getCurrentBookings() != null ? data.getCurrentBookings() : new HashMap<>();
            this.bookingHistory = data.getBookingHistory() != null ? data.getBookingHistory() : new ArrayList<>();
            this.billHistory = data.getBillHistory() != null ? data.getBillHistory() : new ArrayList<>();
            this.bookingCounter = data.getBookingCounter() > 0 ? data.getBookingCounter() : 1000;
        } else {
            // Start fresh with standard rooms as per user request mapping
            for (int i = 101; i <= 103; i++) addRoom(new StandardRoom(i));
            for (int i = 201; i <= 203; i++) addRoom(new DeluxeRoom(i));
            for (int i = 301; i <= 303; i++) addRoom(new LuxuryRoom(i));
        }
    }

    public void saveData() {
        HotelData data = new HotelData(rooms, currentBookings, bookingHistory, billHistory, bookingCounter);
        DataManager.saveData(data);
    }

    private String generateBookingId() {
        bookingCounter++;
        return String.format("B-%04d", bookingCounter);
    }

    public List<Room> getRooms() { return rooms; }
    public Map<Integer, Booking> getCurrentBookings() { return currentBookings; }
    public List<Booking> getBookingHistory() { return bookingHistory; }
    public List<Bill> getBillHistory() { return billHistory; }

    public void addBill(Bill bill) {
        if (billHistory == null) billHistory = new ArrayList<>();
        billHistory.add(bill);
    }

    public void addRoom(Room room) { rooms.add(room); }

    public synchronized boolean bookRoom(Room room, Booking booking) {
        if (room.getStatus() == RoomStatus.AVAILABLE && !currentBookings.containsKey(room.getRoomNumber())) {
            String bookingId = generateBookingId();
            booking.setBookingId(bookingId);
            room.setStatus(RoomStatus.OCCUPIED);
            currentBookings.put(room.getRoomNumber(), booking);
            saveData();
            return true;
        }
        return false;
    }

    /**
     * PROCESS FINAL CHECKOUT
     * Calculates Final Bill, Archives Booking, and Starts Asynchronous Cleaning.
     */
    public synchronized Bill checkout(int roomNumber, Runnable cleaningCallback) {
        if (currentBookings.containsKey(roomNumber)) {
            Booking booking = currentBookings.get(roomNumber);
            Room room = findRoomByNumber(roomNumber);
            
            if (room != null) {
                // UPDATE BOOKING TO ACTUAL SETTLEMENT DATE TO ENSURE DAILY REVENUE CAPTURES IT FOR TODAY
                booking.setCheckOutDate(LocalDate.now());

                // 1. GENERATE FINAL BILL (Full Duration)
                Bill bill = calculateBill(booking, true);
                
                // 2. ARCHIVE BILL & BOOKING
                currentBookings.remove(roomNumber);
                bookingHistory.add(booking);
                addBill(bill);
                
                // 3. START CLEANING (OCCUPIED -> CLEANING)
                room.setStatus(RoomStatus.CLEANING);
                CleaningService cleaningService = new CleaningService(room, cleaningCallback);
                cleaningService.start();
                
                saveData();
                return bill;
            }
        }
        return null;
    }

    /**
     * CENTRALIZED BILL CALCULATION (FOR DYNAMIC VIEW & CHECKOUT)
     * Enforces Formula: (Base*Nights) + (max(0, Extra)*800*Nights) + Amenities
     */
    public Bill calculateBill(Booking booking, boolean isFinal) {
        Room room = findRoomByNumber(booking.getRoomNumber());
        if (room == null) return null;

        LocalDate startDate = booking.getCheckInDate();
        LocalDate endDate = isFinal ? booking.getCheckOutDate() : LocalDate.now();
        
        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        if (nights <= 0) nights = 1; // Minimum charge 1 night

        double roomCharges = nights * room.getBaseTariff();
        
        // Strict Extra Person Calculation (No negative)
        int extraPersons = Math.max(0, booking.getOccupantCount() - room.getMaxCapacity());
        double extraChargeTotal = nights * extraPersons * EXTRA_PERSON_CHARGE_PER_NIGHT;
        
        double amenityTotal = booking.getAmenities().stream().mapToDouble(Amenity::getCost).sum();
        double total = roomCharges + extraChargeTotal + amenityTotal;

        String invoiceText = Bill.generateInvoice(booking.getBookingId(), booking.getGuestName(), 
                                               room.getRoomNumber(), room.getRoomType(), nights, 
                                               room.getBaseTariff(), extraPersons, extraChargeTotal, 
                                               booking.getAmenities(), amenityTotal, total,
                                               startDate, endDate, isFinal);

        return new Bill(booking.getBookingId(), booking.getGuestName(), room.getRoomNumber(), room.getRoomType(),
                        nights, room.getBaseTariff(), extraPersons, extraChargeTotal,
                        booking.getAmenities(), amenityTotal, total, invoiceText,
                        startDate, endDate);
    }

    public Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) return room;
        }
        return null;
    }

    public List<Booking> searchBookings(String query) {
        if (query == null || query.isBlank()) return new ArrayList<>(currentBookings.values());
        String lower = query.toLowerCase();
        List<Booking> results = new ArrayList<>();
        List<Booking> all = new ArrayList<>(currentBookings.values());
        all.addAll(bookingHistory);
        for (Booking b : all) {
            String guestName = b.getGuest() != null ? b.getGuest().getName().toLowerCase() : "";
            if (guestName.contains(lower) ||
                String.valueOf(b.getRoomNumber()).contains(lower) ||
                (b.getBookingId() != null && b.getBookingId().toLowerCase().contains(lower))) {
                results.add(b);
            }
        }
        return results;
    }

    // DASHBOARD ANALYTICS (Revenue Tracking)
    public double calculateTodayRevenue() {
        LocalDate today = LocalDate.now();
        double historical = billHistory.stream()
                .filter(b -> b.getCheckOutDate().equals(today))
                .mapToDouble(Bill::getTotalAmount)
                .sum();
        double live = currentBookings.values().stream()
                .mapToDouble(b -> calculateBill(b, false).getTotalAmount())
                .sum();
        return historical + live;
    }

    public double calculateMonthlyRevenue() {
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        double historical = billHistory.stream()
                .filter(b -> !b.getCheckOutDate().isBefore(monthStart))
                .mapToDouble(Bill::getTotalAmount)
                .sum();
        double live = currentBookings.values().stream()
                .mapToDouble(b -> calculateBill(b, false).getTotalAmount())
                .sum();
        return historical + live;
    }

    public String getMostBookedRoomType() {
        Map<String, Long> counts = bookingHistory.stream()
                .map(b -> findRoomByNumber(b.getRoomNumber()))
                .filter(r -> r != null)
                .collect(Collectors.groupingBy(Room::getRoomType, Collectors.counting()));
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    public String getMostUsedAmenity() {
        Map<Amenity, Long> counts = bookingHistory.stream()
                .flatMap(b -> b.getAmenities().stream())
                .collect(Collectors.groupingBy(a -> a, Collectors.counting()));
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().name())
                .orElse("N/A");
    }
}
