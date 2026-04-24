package com.hotelmanagement.service;

import java.io.*;

public class DataManager {
    private static final String FILE_NAME = "hotel.ser";

    public static void saveData(HotelData data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(data);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static HotelData loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (HotelData) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data, initializing empty state.");
            e.printStackTrace();
            return null;
        }
    }
}
