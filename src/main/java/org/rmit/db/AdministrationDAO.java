package org.rmit.db;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdministrationDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public static final class Row {
        public final String adminId, prescriptionId, residentId, nurseId, medicineName, dose, administeredAt, notes;
        public Row(String adminId, String prescriptionId, String residentId, String nurseId,
                   String medicineName, String dose, String administeredAt, String notes) {
            this.adminId = adminId; this.prescriptionId = prescriptionId; this.residentId = residentId;
            this.nurseId = nurseId; this.medicineName = medicineName; this.dose = dose;
            this.administeredAt = administeredAt; this.notes = notes;
        }
    }

    private static String uuid() { return java.util.UUID.randomUUID().toString(); }

    public void record(String prescriptionId, String residentId, String nurseId,
                       String medName, String dose, String notes) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("""
            INSERT INTO administrations
            (admin_id, prescription_id, resident_id, nurse_id, medicine_name, dose, administered_at, notes)
            VALUES (?,?,?,?,?,?,?,?)
        """)) {
            ps.setString(1, uuid());
            ps.setString(2, prescriptionId);
            ps.setString(3, residentId);
            ps.setString(4, nurseId);
            ps.setString(5, medName);
            ps.setString(6, dose);
            ps.setString(7, LocalDateTime.now().toString());
            ps.setString(8, (notes == null || notes.isBlank()) ? null : notes.trim());
            ps.executeUpdate();
        }
    }

    public List<Row> listForResident(String residentId, int limit) throws SQLException {
        List<Row> out = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("""
            SELECT admin_id, prescription_id, resident_id, nurse_id, medicine_name, dose, administered_at, notes
            FROM administrations
            WHERE resident_id=?
            ORDER BY datetime(administered_at) DESC
            LIMIT ?
        """)) {
            ps.setString(1, residentId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Row(
                            rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)
                    ));
                }
            }
        }
        return out;
    }
}
