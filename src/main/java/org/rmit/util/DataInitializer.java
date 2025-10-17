package org.rmit.util;

import org.rmit.controller.CareHome;
import org.rmit.factory.StaffFactory;
import org.rmit.model.*;

public class DataInitializer {

    public static void seedIfEmpty(CareHome careHome) {
        if (careHome.getStaff("M001") == null)
            careHome.addStaff(StaffFactory.createStaff("manager","M001","Manager Mike","mmike","pass"));
        if (careHome.getStaff("D001") == null)
            careHome.addStaff(StaffFactory.createStaff("doctor","D001","Dr Smith","drsmith","pass"));
        if (careHome.getStaff("N001") == null)
            careHome.addStaff(StaffFactory.createStaff("nurse","N001","Nurse Joy","njoy","pass"));

        careHome.addWard(new Ward("W1"));
        careHome.addWard(new Ward("W2"));

        careHome.addRoomToWard("W1", new Room("W1-R1",1));
        careHome.addRoomToWard("W1", new Room("W1-R2",2));
        careHome.addRoomToWard("W1", new Room("W1-R3",2));

        careHome.addRoomToWard("W1", new Room("W1-R4",2));
        careHome.addRoomToWard("W1", new Room("W1-R5",4));
        careHome.addRoomToWard("W1", new Room("W1-R6",2));

        careHome.addRoomToWard("W2", new Room("W2-R1",2));
        careHome.addRoomToWard("W2", new Room("W2-R2",3));
        careHome.addRoomToWard("W2", new Room("W2-R3",2));
        careHome.addRoomToWard("W2", new Room("W2-R4",3));
        careHome.addRoomToWard("W2", new Room("W2-R5",2));
        careHome.addRoomToWard("W2", new Room("W2-R6",3));
    }

    private DataInitializer() {}
}
