package com.hotelmanagement.model;

import java.io.Serializable;

public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int roomNumber;
    private RoomStatus status;
    private double baseTariff;
    private int maxCapacity;

    public Room(int roomNumber, RoomStatus status, double baseTariff, int maxCapacity) {
        this.roomNumber = roomNumber;
        this.status = status;
        this.baseTariff = baseTariff;
        this.maxCapacity = maxCapacity;
    }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    public double getBaseTariff() { return baseTariff; }
    public void setBaseTariff(double baseTariff) { this.baseTariff = baseTariff; }

    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    public abstract double calculateTariff(long numDays);
    
    public abstract String getRoomType();
    
    @Override
    public String toString() {
        return roomNumber + " - " + getRoomType() + " (" + status + ")";
    }
}
