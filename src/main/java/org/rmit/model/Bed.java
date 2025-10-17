package org.rmit.model;

import org.rmit.exceptions.BedOccupiedException;

import java.io.Serializable;

public class Bed implements Serializable {
    private static final long serialVersionUID = 1L;
    private String bedId;
    private String ward;
    private Resident occupant;

    public Bed(String bedId, String ward) {
        this.bedId = bedId;
        this.ward = ward;
        this.occupant = null;
    }

    public String getBedId() {
        return bedId;
    }

    public Resident getOccupant() {
        return occupant;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public void assignResident(Resident resident) throws BedOccupiedException {
        if (isOccupied()) {
            throw new BedOccupiedException("Bed " + bedId + " is already occupied by " + occupant.getName());
        }
        this.occupant = resident;
        resident.assignBed(this);
    }

    public void vacate() {
        if (occupant != null) {
            occupant.assignBed(null);
            occupant = null;
        }
    }

    @Override
    public String toString() {
        return "Bed{" +
                "id='" + bedId + '\'' +
                ", ward='" + ward + '\'' +
                ", occupant=" + (occupant != null ? occupant.getName() : "Empty") +
                '}';
    }
}