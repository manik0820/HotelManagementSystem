package com.hotelmanagement.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Bill implements Serializable {
    private static final long serialVersionUID = 3L;

    private String bookingId;
    private String guestName;
    private int roomNumber;
    private String roomType;
    private long daysStayed;
    private double baseTariff;
    private int extraGuests;
    private double extraGuestChargeTotal;
    private List<Amenity> amenities;
    private double amenitiesCost;
    private double totalAmount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String fullInvoiceText;

    public Bill(String bookingId, String guestName, int roomNumber, String roomType,
                long daysStayed, double baseTariff, int extraGuests, double extraGuestChargeTotal,
                List<Amenity> amenities, double amenitiesCost,
                double totalAmount, String fullInvoiceText, LocalDate checkInDate, LocalDate checkOutDate) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.daysStayed = daysStayed;
        this.baseTariff = baseTariff;
        this.extraGuests = extraGuests;
        this.extraGuestChargeTotal = extraGuestChargeTotal;
        this.amenities = amenities != null ? new ArrayList<>(amenities) : new ArrayList<>();
        this.amenitiesCost = amenitiesCost;
        this.totalAmount = totalAmount;
        this.fullInvoiceText = fullInvoiceText;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public String getGuestName() { return guestName; }
    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public long getDaysStayed() { return daysStayed; }
    public double getBaseTariff() { return baseTariff; }
    public int getExtraGuests() { return extraGuests; }
    public double getExtraGuestChargeTotal() { return extraGuestChargeTotal; }
    public List<Amenity> getAmenities() { return amenities; }
    public double getAmenitiesCost() { return amenitiesCost; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getFullInvoiceText() { return fullInvoiceText; }

    /**
     * Centralized Invoice Generator for "Amber Echoes" Premium Branding.
     * Enforces itemized breakdown: Base, Extra Persons, and Individual Amenities.
     */
    public static String generateInvoice(String bId, String name, int room, String type, 
                                        long days, double tariff, int extra, double extraCharge, 
                                        List<Amenity> amenities, double aCost, double total,
                                        LocalDate inDate, LocalDate outDate, boolean isFinal) {
        StringBuilder sb = new StringBuilder();
        sb.append("════════════════════════════════════════════════════\n");
        sb.append("            THE WILLOW RETREAT - RESORT          \n");
        sb.append("           ").append(isFinal ? "FINAL SETTLEMENT" : "INTERIM STATEMENT").append("        \n");
        sb.append("════════════════════════════════════════════════════\n\n");
        sb.append(String.format(" Booking ID:     %-20s\n", bId));
        sb.append(String.format(" Guest: %-20s\n", name));
        sb.append(String.format(" Room:  %-20d (%s)\n", room, type));
        sb.append(String.format(" Check-In:       %-20s\n", inDate));
        sb.append(String.format(" Check-Out:      %-20s\n", outDate));
        sb.append(String.format(" Duration:       %-20s nights\n", days));
        sb.append("\n────────────────────────────────────────────────────\n");
        sb.append(String.format(" ITEM DESCRIPTION                 RATE      TOTAL\n"));
        sb.append("────────────────────────────────────────────────────\n");
        
        // Base Tariffs
        sb.append(String.format(" Room Base (%d nights)        %10.2f %10.2f\n", days, tariff, days * tariff));
        
        // Extra Person Breakdown
        if (extra > 0) {
            sb.append(String.format(" Extra Person Charge (%d x %d)   %10.2f %10.2f\n", extra, (int)days, 800.0, extraCharge));
        }
        
        // Amenities Itemized
        if (!amenities.isEmpty()) {
            sb.append("\n [Amenities]\n");
            for (Amenity a : amenities) {
                sb.append(String.format("  - %-25s %10s %10.2f\n", a.name(), "", a.getCost()));
            }
            sb.append(String.format(" Amenities Subtotal:              %10s %10.2f\n", "", aCost));
        }

        sb.append("────────────────────────────────────────────────────\n");
        sb.append(String.format(" GRAND TOTAL SETTLEMENT           %10s ₹%10.2f\n", "", total));
        sb.append("────────────────────────────────────────────────────\n\n");
        sb.append(" Thank you for experiencing heritage luxury at The Willow Retreat.\n");
        sb.append(isFinal ? "      We hope to welcome you again, Excellency!       \n" : 
                            "    Enjoy the remainder of your stay, Excellency!     \n");
        sb.append("════════════════════════════════════════════════════\n");
        return sb.toString();
    }
}
