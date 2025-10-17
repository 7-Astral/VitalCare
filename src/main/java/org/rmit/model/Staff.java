package org.rmit.model;

import org.rmit.exceptions.ShiftViolationException;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Staff implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String staffId;
    protected String name;
    protected String username;
    public String password;
    protected List<Shift> shifts;

    public Staff(String staffId, String name, String username, String password) {
        this.staffId = staffId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.shifts = new ArrayList<>();
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public List<Shift> getShifts() {
        return shifts;
    }

    public void addShift(Shift shift) throws ShiftViolationException {
        long sameDayCount = shifts.stream()
                .filter(s -> s.getDate().equals(shift.getDate()))
                .count();
        if (sameDayCount >= 2) {
            throw new ShiftViolationException("Cannot assign more than 2 shifts per day to " + name);
        }
        shifts.add(shift);
    }

    public boolean isRostered(LocalDateTime dateTime) {
        System.out.println(shifts+"SDDS");
        System.out.println(shifts.stream()+"SD2");
        return shifts.stream().anyMatch(s -> s.covers(dateTime));
    }

    public abstract String getRole();

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) { this.password = password; }
    public String getUsername() {
        return username;
    }
}
