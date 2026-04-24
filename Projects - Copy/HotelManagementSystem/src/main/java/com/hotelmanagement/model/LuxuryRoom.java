package com.hotelmanagement.model;

public class LuxuryRoom extends Room {
    private static final long serialVersionUID = 1L;

    public LuxuryRoom(int roomNumber) {
        super(roomNumber, RoomStatus.AVAILABLE, 7500.0, 4);
    }

    @Override
    public double calculateTariff(long numDays) {
        return getBaseTariff() * numDays;
    }

    @Override
    public String getRoomType() {
        return "Luxury";
    }
}
