package org.rmit.tests;

import org.rmit.db.DatabaseManager;
import java.sql.Connection;
import java.sql.Statement;

public final class TestUtils {
    private TestUtils() {}

    public static void resetDatabase() throws Exception {
        Connection c = DatabaseManager.getInstance().getConnection();
        String[] stmts = new String[]{
                "DELETE FROM administrations",
                "DELETE FROM prescription_medicines",
                "DELETE FROM prescriptions",
                "DELETE FROM beds",
                "DELETE FROM rooms",
                "DELETE FROM wards",
                "DELETE FROM residents",
                "DELETE FROM shifts",
                "DELETE FROM staff",
                "DELETE FROM logs",
                "VACUUM"
        };
        try (Statement s = c.createStatement()) {
            for (String sql : stmts) {
                try { s.executeUpdate(sql); } catch (Exception ignored) {}
            }
        }
    }
}