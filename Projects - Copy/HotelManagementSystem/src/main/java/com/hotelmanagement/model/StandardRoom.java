package com.hotelmanagement.model;

public class StandardRoom extends Room {
    private static final long serialVersionUID = 1L;

    public StandardRoom(int roomNumber) {
        super(roomNumber, RoomStatus.AVAILABLE, 2500.0, 2);
    }

    @Override
    public double calculateTariff(long numDays) {
        return getBaseTariff() * numDays;
    }

    @Override
    public String getRoomType() {
        return "Standard";
    }
}
