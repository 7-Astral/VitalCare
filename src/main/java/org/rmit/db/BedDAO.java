package org.rmit.db;

import java.sql.*;
import java.util.*;

public class BedDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(String bedId, String wardId, String roomId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO beds (bed_id, ward_id, room_id) VALUES (?, ?, ?)")) {
            ps.setString(1, bedId);
            ps.setString(2, wardId);
            ps.setString(3, roomId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void setOccupant(String bedId, String residentIdOrNull) throws SQLException  {
        if (residentIdOrNull != null) {
            String existingBed = findBedOfResident(residentIdOrNull);
            if (existingBed != null && !existingBed.equals(bedId)) {
                throw new SQLException("Resident " + residentIdOrNull + " already occupies " + existingBed);
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE beds SET occupant_id=? WHERE bed_id=?")) {
            if (residentIdOrNull == null) ps.setNull(1, Types.VARCHAR);
            else ps.setString(1, residentIdOrNull);
            ps.setString(2, bedId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getOccupant(String bedId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT occupant_id FROM beds WHERE bed_id=?")) {
            ps.setString(1, bedId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean exists(String bedId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM beds WHERE bed_id=?")) {
            ps.setString(1, bedId);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<String> listFreeBeds() {
        List<String> ids = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT bed_id FROM beds WHERE occupant_id IS NULL ORDER BY bed_id")) {
            while (rs.next()) ids.add(rs.getString(1));
        } catch (SQLException e) { e.printStackTrace(); }
        return ids;
    }

    public List<String> listByRoom(String roomId) {
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT bed_id FROM beds WHERE room_id=? ORDER BY bed_id")) {
            ps.setString(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getString(1));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return ids;
    }

    public String findBedOfResident(String residentId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT bed_id FROM beds WHERE occupant_id=?")) {
            ps.setString(1, residentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
