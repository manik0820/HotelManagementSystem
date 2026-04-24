package com.hotelmanagement.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Booking implements Serializable {
    private static final long serialVersionUID = 2L;

    private String bookingId;
    private Guest guest;
    private int roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private List<Amenity> amenities;
    private int occupantCount;

    public Booking(String bookingId, Guest guest, int roomNumber, LocalDate checkInDate, LocalDate checkOutDate, List<Amenity> amenities, int occupantCount) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.amenities = amenities != null ? new ArrayList<>(amenities) : new ArrayList<>();
        this.occupantCount = occupantCount;
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public List<Amenity> getAmenities() { return amenities; }
    public void setAmenities(List<Amenity> amenities) { this.amenities = new ArrayList<>(amenities); }

    public int getOccupantCount() { return occupantCount; }
    public void setOccupantCount(int occupantCount) { this.occupantCount = occupantCount; }

    // Helper for TableView property access
    public String getGuestName() { return guest != null ? guest.getName() : ""; }
    public String getGuestPhone() { return guest != null ? guest.getPhone() : ""; }
    public String getGuestIdMasked() { return guest != null ? guest.getMaskedId() : ""; }
}
