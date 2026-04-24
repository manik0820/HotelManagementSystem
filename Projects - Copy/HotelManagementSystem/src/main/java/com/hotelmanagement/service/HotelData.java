package com.hotelmanagement.service;

import com.hotelmanagement.model.Booking;
import com.hotelmanagement.model.Room;
import com.hotelmanagement.model.Bill;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class HotelData implements Serializable {
    private static final long serialVersionUID = 3L;

    private List<Room> rooms;
    private Map<Integer, Booking> currentBookings;
    private List<Booking> bookingHistory;
    private List<Bill> billHistory;
    private int bookingCounter;

    public HotelData(List<Room> rooms, Map<Integer, Booking> currentBookings,
                     List<Booking> bookingHistory, List<Bill> billHistory, int bookingCounter) {
        this.rooms = rooms;
        this.currentBookings = currentBookings;
        this.bookingHistory = bookingHistory;
        this.billHistory = billHistory;
        this.bookingCounter = bookingCounter;
    }

    public List<Room> getRooms() { return rooms; }
    public Map<Integer, Booking> getCurrentBookings() { return currentBookings; }
    public List<Booking> getBookingHistory() { return bookingHistory; }
    public List<Bill> getBillHistory() { return billHistory; }
    public int getBookingCounter() { return bookingCounter; }
}
