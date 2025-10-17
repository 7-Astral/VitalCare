package org.rmit.db;

import java.sql.*;
import java.util.*;

public class RoomDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(String roomId, String wardId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO rooms (room_id, ward_id) VALUES (?, ?)")) {
            ps.setString(1, roomId);
            ps.setString(2, wardId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> listByWard(String wardId) {
        List<String> rooms = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT room_id FROM rooms WHERE ward_id=? ORDER BY room_id")) {
            ps.setString(1, wardId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rooms.add(rs.getString(1));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return rooms;
    }

    public boolean exists(String roomId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM rooms WHERE room_id=?")) {
            ps.setString(1, roomId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public String getWardIdForRoom(String roomId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT ward_id FROM rooms WHERE room_id=?")) {
            ps.setString(1, roomId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    public java.util.List<String> listRoomsForWard(String wardId) {
        var list = new java.util.ArrayList<String>();
        try (var ps = conn.prepareStatement("SELECT room_id FROM rooms WHERE ward_id=? ORDER BY room_id")) {
            ps.setString(1, wardId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString(1));
            }
        } catch (java.sql.SQLException e) { e.printStackTrace(); }
        return list;
    }


}
