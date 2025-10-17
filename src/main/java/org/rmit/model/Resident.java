package org.rmit.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Resident implements Serializable {
    private static final long serialVersionUID = 1L;
    private String residentId;
    private String name;
    private int age;
    private String gender;
    private Bed assignedBed;
    private List<Prescription> prescriptions;

    public Resident(String residentId, String name, int age, String gender) {
        this.residentId = residentId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.prescriptions = new ArrayList<>();
    }

    public String getResidentId() {
        return residentId;
    }

    public String getName() {
        return name;
    }

    public Bed getAssignedBed() {
        return assignedBed;
    }

    void assignBed(Bed bed) { // package-private, only CareHome should call
        this.assignedBed = bed;
    }

    public List<Prescription> getPrescriptions() {
        return prescriptions;
    }

    public void addPrescription(Prescription p) {
        prescriptions.add(p);
    }

    @Override
    public String toString() {
        return "Resident{" +
                "id='" + residentId + '\'' +
                ", name='" + name + '\'' +
                ", bed=" + (assignedBed != null ? assignedBed.getBedId() : "None") +
                '}';
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }
}