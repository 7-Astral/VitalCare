package org.rmit.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ward implements Serializable {
    private static final long serialVersionUID = 1L;
    private String wardId;
    private List<Room> rooms = new ArrayList<>();
    public Ward(String wardId){
        this.wardId=wardId;
    }
    public void addRoom(Room room) {
        rooms.add(room);
    }
    public List<Room> getRooms() {
        return rooms;
    }
    public String getWardId(){
        return wardId;
    }
    public String toString() {
        return "Ward " + wardId + " with " + rooms.size() + " rooms.";
    }
    public int getTotalBeds() {
        int count = 0;
        for (Room room : rooms) {
            count += room.getBeds().size();
        }
        return count;
    }

}
