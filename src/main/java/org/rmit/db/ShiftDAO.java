package org.rmit.db;

import org.rmit.model.Shift;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class ShiftDAO {
    private final Connection conn = DatabaseManager.getInstance().getConnection();

    public void insert(String staffId, Shift shift) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO shifts (staff_id, date, start_time, end_time) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, staffId);
            ps.setString(2, shift.getDate().toString());
            ps.setString(3, shift.getStartTime().toString());
            ps.setString(4, shift.getEndTime().toString());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Shift> listForStaff(String staffId) {
        List<Shift> shifts = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT date, start_time, end_time FROM shifts WHERE staff_id=? ORDER BY date, start_time")) {
            ps.setString(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    shifts.add(new Shift(
                            LocalDate.parse(rs.getString("date")),
                            LocalTime.parse(rs.getString("start_time")),
                            LocalTime.parse(rs.getString("end_time"))
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return shifts;
    }

    public boolean remove(String staffId, Shift shift) {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM shifts WHERE staff_id=? AND date=? AND start_time=? AND end_time=?")) {
            ps.setString(1, staffId);
            ps.setString(2, shift.getDate().toString());
            ps.setString(3, shift.getStartTime().toString());
            ps.setString(4, shift.getEndTime().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Shift> listForStaffOnDate(String staffId, LocalDate date) {
        List<Shift> shifts = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT date, start_time, end_time FROM shifts WHERE staff_id=? AND date=? ORDER BY start_time")) {
            ps.setString(1, staffId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    shifts.add(new Shift(
                            LocalDate.parse(rs.getString("date")),
                            LocalTime.parse(rs.getString("start_time")),
                            LocalTime.parse(rs.getString("end_time"))
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return shifts;
    }

    public boolean overlapsOnDate(String staffId, LocalDate date, LocalTime start, LocalTime end) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT start_time, end_time FROM shifts WHERE staff_id=? AND date=?")) {
            ps.setString(1, staffId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalTime s = LocalTime.parse(rs.getString("start_time"));
                    LocalTime e = LocalTime.parse(rs.getString("end_time"));
                    // overlap if NOT (end <= s OR start >= e)
                    boolean overlap = !(end.compareTo(s) <= 0 || start.compareTo(e) >= 0);
                    if (overlap) return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public long countOnDate(String staffId, LocalDate date) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM shifts WHERE staff_id=? AND date=?")) {
            ps.setString(1, staffId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0L;
    }

    public int totalHoursOnDate(String staffId, LocalDate date) {
        int total = 0;
        for (Shift s : listForStaffOnDate(staffId, date)) {
            total += s.getDurationHours();
        }
        return total;
    }
}
