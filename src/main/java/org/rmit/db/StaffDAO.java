package org.rmit.db;

import org.rmit.model.*;
import java.sql.*;
import java.util.*;

public class StaffDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(Staff staff) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO staff (staff_id, name, username, password, role) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, staff.getStaffId());
            ps.setString(2, staff.getName());
            ps.setString(3, staff.getUsername());
            ps.setString(4, staff.getPassword());
            ps.setString(5, staff.getRole());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean existsById(String staffId) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM staff WHERE staff_id=?")) {
            ps.setString(1, staffId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean existsByUsername(String username) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM staff WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public void updatePassword(String staffId, String newPassword) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE staff SET password=? WHERE staff_id=?")) {
            ps.setString(1, newPassword);
            ps.setString(2, staffId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Staff get(String staffId) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM staff WHERE staff_id=?")) {
            ps.setString(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return toStaff(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Staff> list() {
        List<Staff> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM staff ORDER BY staff_id")) {
            while (rs.next()) list.add(toStaff(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Staff toStaff(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        return switch (role) {
            case "Doctor" -> new Doctor(rs.getString("staff_id"), rs.getString("name"),
                    rs.getString("username"), rs.getString("password"));
            case "Nurse"  -> new Nurse(rs.getString("staff_id"), rs.getString("name"),
                    rs.getString("username"), rs.getString("password"));
            case "Manager"-> new Manager(rs.getString("staff_id"), rs.getString("name"),
                    rs.getString("username"), rs.getString("password"));
            default -> throw new SQLException("Unknown role: " + role);
        };
    }

    public List<String> getAllNurseIds() {
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT staff_id FROM staff WHERE role='Nurse'")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getString("staff_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public List<String> getAllDoctorIds() {
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT staff_id FROM staff WHERE role='Doctor'")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getString("staff_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }
    private Staff mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("staff_id");
        String name = rs.getString("name");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String role = rs.getString("role");

        return switch (role) {
            case "Manager" -> new Manager(id, name, username, password);
            case "Doctor"  -> new Doctor(id, name, username, password);
            case "Nurse"   -> new Nurse(id, name, username, password);
            default -> {
                if (id != null && id.startsWith("M")) yield new Manager(id, name, username, password);
                if (id != null && id.startsWith("D")) yield new Doctor(id, name, username, password);
                if (id != null && id.startsWith("N")) yield new Nurse(id, name, username, password);
                yield new Nurse(id, name, username, password);
            }
        };
    }
    public Staff findByUsername(String username) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT staff_id, name, username, password, role FROM staff WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
