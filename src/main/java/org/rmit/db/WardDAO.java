package org.rmit.db;

import java.sql.*;
import java.util.*;

public class WardDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(String wardId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO wards (ward_id) VALUES (?)")) {
            ps.setString(1, wardId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> list() {
        List<String> wards = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT ward_id FROM wards ORDER BY ward_id")) {
            while (rs.next()) wards.add(rs.getString(1));
        } catch (SQLException e) { e.printStackTrace(); }
        return wards;
    }

    public boolean exists(String wardId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM wards WHERE ward_id=?")) {
            ps.setString(1, wardId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
    public java.util.List<String> listIds() {
        var list = new java.util.ArrayList<String>();
        try (var ps = conn.prepareStatement("SELECT ward_id FROM wards ORDER BY ward_id");
             var rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        } catch (java.sql.SQLException e) { e.printStackTrace(); }
        return list;
    }
}
