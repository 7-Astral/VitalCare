package org.rmit.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    private String roomId;
    private List<Bed> beds = new ArrayList<>();

    public Room(String roomId, int numberOfBeds) {
        this.roomId = roomId;
        for (int i = 1; i <= numberOfBeds; i++) {
            beds.add(new Bed(roomId + "-B" + i, roomId));
        }
    }
    public String getRoomId() {
        return roomId;
    }
    public void addBed(Bed bed) {
        beds.add(bed);
    }
    public List<Bed> getBeds() {
        return beds;
    }

    @Override
    public String toString() {
        return "Room " + roomId + " with " + beds.size() + " beds.";
    }
}
