package com.hotelmanagement.model;

public class DeluxeRoom extends Room {
    private static final long serialVersionUID = 1L;

    public DeluxeRoom(int roomNumber) {
        super(roomNumber, RoomStatus.AVAILABLE, 4500.0, 3);
    }

    @Override
    public double calculateTariff(long numDays) {
        return getBaseTariff() * numDays;
    }

    @Override
    public String getRoomType() {
        return "Deluxe";
    }
}
