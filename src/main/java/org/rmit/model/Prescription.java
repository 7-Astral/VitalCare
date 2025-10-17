package org.rmit.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;
    private String prescriptionId;
    private String doctorId;
    private List<MedicineEntry> medicines;

    public Prescription(String prescriptionId, String doctorId) {
        this.prescriptionId = prescriptionId;
        this.doctorId = doctorId;
        this.medicines = new ArrayList<>();
    }

    public String getPrescriptionId() { return prescriptionId; }

    public String getDoctorId() { return doctorId; }

    public void addMedicine(MedicineEntry med) {
        medicines.add(med);
    }

    public List<MedicineEntry> getMedicines() {
        return medicines;
    }

    @Override
    public String toString() {
        return "Prescription{" +
                "id='" + prescriptionId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", medicines=" + medicines +
                '}';
    }
}
