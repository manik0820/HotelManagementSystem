package com.hotelmanagement.model;

import java.io.Serializable;

public class Guest implements Serializable {
    private static final long serialVersionUID = 2L;

    private String name;
    private String phone;
    private String idType;     // "Aadhaar" or "Passport"
    private String idNumber;

    public Guest(String name, String phone, String idType, String idNumber) {
        this.name = name;
        this.phone = phone;
        this.idType = idType;
        this.idNumber = idNumber;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getMaskedId() {
        if (idNumber == null || idNumber.length() < 4) return idNumber;
        return "****-****-" + idNumber.substring(idNumber.length() - 4);
    }
}
