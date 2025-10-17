package org.rmit.db;

import org.rmit.model.MedicineEntry;
import org.rmit.model.Prescription;

import java.sql.*;
import java.time.LocalTime;
import java.util.*;

public class PrescriptionDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insertPrescription(String prescriptionId, String residentId, String doctorId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR REPLACE INTO prescriptions (prescription_id, resident_id, doctor_id) VALUES (?, ?, ?)")) {
            ps.setString(1, prescriptionId);
            ps.setString(2, residentId);
            ps.setString(3, doctorId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void addMedicine(String prescriptionId, MedicineEntry med) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO medicines (prescription_id, medicine_name, dose, time) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, prescriptionId);
            ps.setString(2, med.getMedicineName());
            ps.setString(3, med.getDose());
            ps.setString(4, med.getAdministrationTime().toString());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Prescription get(String prescriptionId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM prescriptions WHERE prescription_id=?")) {
            ps.setString(1, prescriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Prescription p = new Prescription(
                            rs.getString("prescription_id"),
                            rs.getString("doctor_id")
                    );
                    try (PreparedStatement psm = conn.prepareStatement(
                            "SELECT medicine_name, dose, time FROM medicines WHERE prescription_id=? ORDER BY medicine_id")) {
                        psm.setString(1, prescriptionId);
                        try (ResultSet rm = psm.executeQuery()) {
                            while (rm.next()) {
                                p.addMedicine(new MedicineEntry(
                                        rm.getString("medicine_name"),
                                        rm.getString("dose"),
                                        LocalTime.parse(rm.getString("time"))
                                ));
                            }
                        }
                    }
                    return p;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public java.util.List<org.rmit.model.Prescription> listForResident(String residentId) {
        var map = new java.util.LinkedHashMap<String, org.rmit.model.Prescription>();
        try (var ps = conn.prepareStatement(
                "SELECT p.prescription_id, p.doctor_id, m.medicine_name, m.dose, m.time " +
                        "FROM prescriptions p LEFT JOIN medicines m ON p.prescription_id = m.prescription_id " +
                        "WHERE p.resident_id=? ORDER BY p.prescription_id")) {
            ps.setString(1, residentId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    String pid = rs.getString("prescription_id");
                    String did = rs.getString("doctor_id");
                    var p = map.computeIfAbsent(pid, k -> new org.rmit.model.Prescription(pid, did));

                    String medName = rs.getString("medicine_name");
                    if (medName != null) {
                        String dose = rs.getString("dose");
                        java.time.LocalTime time = java.time.LocalTime.parse(rs.getString("time"));
                        p.addMedicine(new org.rmit.model.MedicineEntry(medName, dose, time));
                    }
                }
            }
        } catch (java.sql.SQLException e) { e.printStackTrace(); }
        return new java.util.ArrayList<>(map.values());
    }
    public void upsertMedicine(String prescriptionId, MedicineEntry med) {
        final String sql =
                "INSERT INTO medicines (prescription_id, medicine_name, dose, time) " +
                        "VALUES (?, ?, ?, ?) " +
                        "ON CONFLICT(prescription_id, medicine_name) DO UPDATE SET " +
                        "  dose = excluded.dose, " +
                        "  time = excluded.time";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescriptionId);
            ps.setString(2, med.getMedicineName());
            ps.setString(3, med.getDose());

            LocalTime t = med.getAdministrationTime();
            ps.setString(4, t != null ? t.toString() : null);

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to upsert medicine", e);
        }
    }
}

