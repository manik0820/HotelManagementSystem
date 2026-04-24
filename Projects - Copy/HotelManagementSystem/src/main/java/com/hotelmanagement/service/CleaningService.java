package com.hotelmanagement.service;

import com.hotelmanagement.model.Room;
import com.hotelmanagement.model.RoomStatus;
import javafx.application.Platform;

public class CleaningService extends Thread {
    private final Room room;
    private final Runnable onComplete;

    public CleaningService(Room room, Runnable onComplete) {
        this.room = room;
        this.onComplete = onComplete;
    }

    @Override
    public void run() {
        try {
            System.out.println("Started cleaning room: " + room.getRoomNumber());
            // Royal Cleaning duration (3.5 seconds)
            Thread.sleep(6000);
            room.setStatus(RoomStatus.AVAILABLE);
            System.out.println("Finished cleaning room: " + room.getRoomNumber());

            if (onComplete != null) {
                Platform.runLater(onComplete);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
