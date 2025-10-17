package org.rmit.db;

import java.sql.*;

public class ArchiveDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void ensureArchiveTables() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS residents_archive (
                  resident_id TEXT NOT NULL,
                  name        TEXT NOT NULL,
                  age         INTEGER NOT NULL,
                  gender      TEXT NOT NULL,
                  archived_at TEXT NOT NULL,
                  archived_by TEXT NOT NULL,
                  PRIMARY KEY (resident_id, archived_at)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS prescriptions_archive (
                  prescription_id TEXT NOT NULL,
                  resident_id     TEXT NOT NULL,
                  doctor_id       TEXT NOT NULL,
                  archived_at     TEXT NOT NULL,
                  archived_by     TEXT NOT NULL,
                  PRIMARY KEY (prescription_id, archived_at)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS medicines_archive (
                  medicine_id     INTEGER NOT NULL,
                  prescription_id TEXT NOT NULL,
                  medicine_name   TEXT NOT NULL,
                  dose            TEXT NOT NULL,
                  time            TEXT NOT NULL,
                  archived_at     TEXT NOT NULL,
                  archived_by     TEXT NOT NULL,
                  PRIMARY KEY (medicine_id, archived_at)
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS administrations_archive (
                  admin_id        TEXT NOT NULL,
                  prescription_id TEXT,
                  resident_id     TEXT NOT NULL,
                  nurse_id        TEXT NOT NULL,
                  medicine_name   TEXT NOT NULL,
                  dose            TEXT NOT NULL,
                  administered_at TEXT NOT NULL,
                  notes           TEXT,
                  archived_at     TEXT NOT NULL,
                  archived_by     TEXT NOT NULL,
                  PRIMARY KEY (admin_id, archived_at)
                )
            """);
        }
    }

    public static final class Summary {
        public final String residentId;
        public final int rxCount, medCount, adminCount;
        public Summary(String residentId, int rxCount, int medCount, int adminCount) {
            this.residentId = residentId; this.rxCount = rxCount; this.medCount = medCount; this.adminCount = adminCount;
        }
    }

    public Summary dischargeAndArchive(String residentId, String archivedByStaffId) throws SQLException {
        final String now = java.time.LocalDateTime.now().toString();
        int rxCount = 0, medCount = 0, adminCount = 0;

        conn.setAutoCommit(false);
        try {
            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO residents_archive (resident_id, name, age, gender, archived_at, archived_by)
                SELECT resident_id, name, age, gender, ?, ?
                FROM residents WHERE resident_id = ?
            """)) {
                ps.setString(1, now);
                ps.setString(2, archivedByStaffId);
                ps.setString(3, residentId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO prescriptions_archive (prescription_id, resident_id, doctor_id, archived_at, archived_by)
                SELECT prescription_id, resident_id, doctor_id, ?, ?
                FROM prescriptions WHERE resident_id = ?
            """)) {
                ps.setString(1, now);
                ps.setString(2, archivedByStaffId);
                ps.setString(3, residentId);
                rxCount = ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO medicines_archive
                (medicine_id, prescription_id, medicine_name, dose, time, archived_at, archived_by)
                SELECT m.medicine_id, m.prescription_id, m.medicine_name, m.dose, m.time, ?, ?
                FROM medicines m
                JOIN prescriptions p ON p.prescription_id = m.prescription_id
                WHERE p.resident_id = ?
            """)) {
                ps.setString(1, now);
                ps.setString(2, archivedByStaffId);
                ps.setString(3, residentId);
                medCount = ps.executeUpdate();
            }

            boolean hasAdmins = tableExists("administrations");
            if (hasAdmins) {
                try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO administrations_archive
                    (admin_id, prescription_id, resident_id, nurse_id, medicine_name, dose, administered_at, notes, archived_at, archived_by)
                    SELECT admin_id, prescription_id, resident_id, nurse_id, medicine_name, dose, administered_at, notes, ?, ?
                    FROM administrations
                    WHERE resident_id = ?
                """)) {
                    ps.setString(1, now);
                    ps.setString(2, archivedByStaffId);
                    ps.setString(3, residentId);
                    adminCount = ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE beds SET occupant_id = NULL WHERE occupant_id = ?")) {
                ps.setString(1, residentId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("""
                DELETE FROM medicines
                WHERE prescription_id IN (SELECT prescription_id FROM prescriptions WHERE resident_id=?)
            """)) {
                ps.setString(1, residentId);
                ps.executeUpdate();
            }
            if (hasAdmins) {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM administrations WHERE resident_id=?")) {
                    ps.setString(1, residentId);
                    ps.executeUpdate();
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM prescriptions WHERE resident_id=?")) {
                ps.setString(1, residentId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM residents WHERE resident_id=?")) {
                ps.setString(1, residentId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO logs (staff_id, action, timestamp) VALUES (?,?,?)")) {
                ps.setString(1, archivedByStaffId);
                ps.setString(2, "Discharged + archived resident " + residentId);
                ps.setString(3, now);
                ps.executeUpdate();
            }

            conn.commit();
            return new Summary(residentId, rxCount, medCount, adminCount);

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private boolean tableExists(String table) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
