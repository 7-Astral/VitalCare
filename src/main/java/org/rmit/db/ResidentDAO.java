package org.rmit.db;

import org.rmit.model.Resident;
import java.sql.*;
import java.util.*;

public class ResidentDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(Resident r) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO residents (resident_id, name, age, gender) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, r.getResidentId());
            ps.setString(2, r.getName());
            ps.setInt(3, r.getAge());
            ps.setString(4, r.getGender());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Resident get(String residentId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM residents WHERE resident_id=?")) {
            ps.setString(1, residentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Resident(
                            rs.getString("resident_id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender")
                    );
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Resident> list() {
        List<Resident> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM residents ORDER BY resident_id")) {
            while (rs.next()) {
                list.add(new Resident(
                        rs.getString("resident_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public boolean exists(String residentId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM residents WHERE resident_id=?")) {
            ps.setString(1, residentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
    public void update(Resident r) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE residents SET name=?, age=?, gender=? WHERE resident_id=?")) {
            ps.setString(1, r.getName());
            ps.setInt(2, r.getAge());
            ps.setString(3, r.getGender());
            ps.setString(4, r.getResidentId());
            ps.executeUpdate();
        }
    }
}
