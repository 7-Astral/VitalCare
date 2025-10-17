package org.rmit.model;

import java.io.Serializable;
import java.time.LocalTime;

public class MedicineEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private String medicineName;
    private String dose;
    private LocalTime administrationTime;

    public MedicineEntry(String medicineName, String dose, LocalTime administrationTime) {
        this.medicineName = medicineName;
        this.dose = dose;
        this.administrationTime = administrationTime;
    }

    public String getMedicineName() { return medicineName; }
    public String getDose() { return dose; }
    public LocalTime getAdministrationTime() { return administrationTime; }

    @Override
    public String toString() {
        return medicineName + " (" + dose + ") at " + administrationTime;
    }
}