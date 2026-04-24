package com.hotelmanagement.model;

public enum Amenity {
    BREAKFAST(500.0),
    SPA(1500.0),
    LAUNDRY(300.0),
    WIFI_GYM(400.0),
    HERITAGE_TOUR(2000.0),
    HERITAGE_DINING(3500.0),
    CULTURAL_EVENING(1200.0);

    private final double cost;

    Amenity(double cost) {
        this.cost = cost;
    }

    public double getCost() {
        return cost;
    }
}
