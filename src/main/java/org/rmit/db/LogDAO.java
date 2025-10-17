package org.rmit.db;

import org.rmit.model.LogEntry;
import java.sql.*;
import java.util.*;

public class LogDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(LogEntry log) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO logs (staff_id, action, timestamp) VALUES (?, ?, ?)")) {
            ps.setString(1, log.getStaffId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getTimestamp().toString());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<LogEntry> listAll() {
        List<LogEntry> logs = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT staff_id, action, timestamp FROM logs ORDER BY log_id DESC")) {
            while (rs.next()) {
                logs.add(new LogEntry(rs.getString("staff_id"), rs.getString("action")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return logs;
    }
}
