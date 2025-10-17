package org.rmit.factory;

import org.rmit.model.Doctor;
import org.rmit.model.Manager;
import org.rmit.model.Nurse;
import org.rmit.model.Staff;

public class StaffFactory {

    public static Staff createStaff(String type, String staffId, String name, String username, String password) {
        switch(type.toLowerCase()) {
            case "doctor": return new Doctor(staffId, name, username, password);
            case "nurse": return new Nurse(staffId, name, username, password);
            case "manager": return new Manager(staffId, name, username, password);
            default: throw new IllegalArgumentException("Unknown staff type: " + type);
        }
    }
}