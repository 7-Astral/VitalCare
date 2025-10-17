package org.rmit.db;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:carehome.db";
    private static DatabaseManager instance;
    private final Connection connection;

    private DatabaseManager() {
        try {
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("SQLite JDBC driver not found on classpath. " +
                        "Add org.xerial:sqlite-jdbc to your build.", e);
            }
            connection = DriverManager.getConnection(DB_URL);
            initializeSchema();
            System.out.println("Connected to SQLite database at " + DB_URL);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to SQLite", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void initializeSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                PRAGMA foreign_keys = ON;
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS staff (
                    staff_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS residents (
                    resident_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    age INTEGER NOT NULL,
                    gender TEXT NOT NULL
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS wards (
                    ward_id TEXT PRIMARY KEY
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rooms (
                    room_id TEXT PRIMARY KEY,
                    ward_id TEXT NOT NULL,
                    FOREIGN KEY (ward_id) REFERENCES wards(ward_id) ON DELETE CASCADE
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS beds (
                    bed_id TEXT PRIMARY KEY,
                    ward_id TEXT NOT NULL,
                    room_id TEXT NOT NULL,
                    occupant_id TEXT,
                    FOREIGN KEY (ward_id) REFERENCES wards(ward_id) ON DELETE CASCADE,
                    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
                    FOREIGN KEY (occupant_id) REFERENCES residents(resident_id) ON DELETE SET NULL
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS shifts (
                    shift_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    staff_id TEXT NOT NULL,
                    date TEXT NOT NULL,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE CASCADE
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS prescriptions (
                    prescription_id TEXT PRIMARY KEY,
                    resident_id TEXT NOT NULL,
                    doctor_id TEXT NOT NULL,
                    FOREIGN KEY (resident_id) REFERENCES residents(resident_id) ON DELETE CASCADE,
                    FOREIGN KEY (doctor_id) REFERENCES staff(staff_id) ON DELETE CASCADE
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS medicines (
                    medicine_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    prescription_id TEXT NOT NULL,
                    medicine_name TEXT NOT NULL,
                    dose TEXT NOT NULL,
                    time TEXT NOT NULL,
                    FOREIGN KEY (prescription_id) REFERENCES prescriptions(prescription_id) ON DELETE CASCADE
                );
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    staff_id TEXT,
                    action TEXT NOT NULL,
                    timestamp TEXT NOT NULL
                );
            """);
                stmt.executeUpdate(
                        "CREATE UNIQUE INDEX IF NOT EXISTS ux_medicines_rx_name " +
                                "ON medicines(prescription_id, medicine_name)"
                );
            stmt.executeUpdate("""
    CREATE TABLE IF NOT EXISTS administrations (
        admin_id        TEXT PRIMARY KEY,
        prescription_id TEXT NOT NULL REFERENCES prescriptions(prescription_id) ON DELETE CASCADE,
        resident_id     TEXT NOT NULL REFERENCES residents(resident_id) ON DELETE CASCADE,
        nurse_id        TEXT NOT NULL REFERENCES staff(staff_id) ON DELETE CASCADE,
        medicine_name   TEXT NOT NULL,
        dose            TEXT NOT NULL,
        administered_at TEXT NOT NULL,
        notes           TEXT
    );
""");

            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_admin_resident ON administrations(resident_id);");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_admin_time ON administrations(administered_at);");
            stmt.executeUpdate("""
    CREATE TABLE IF NOT EXISTS residents_archive (
        resident_id TEXT NOT NULL,
        name        TEXT NOT NULL,
        age         INTEGER NOT NULL,
        gender      TEXT NOT NULL,
        archived_at TEXT NOT NULL,
        archived_by TEXT NOT NULL,
        PRIMARY KEY (resident_id, archived_at)
    );
""");
            stmt.executeUpdate("""
    CREATE TABLE IF NOT EXISTS prescriptions_archive (
        prescription_id TEXT NOT NULL,
        resident_id     TEXT NOT NULL,
        doctor_id       TEXT NOT NULL,
        archived_at     TEXT NOT NULL,
        archived_by     TEXT NOT NULL,
        PRIMARY KEY (prescription_id, archived_at)
    );
""");

            stmt.executeUpdate("""
    CREATE TABLE IF NOT EXISTS medicines_archive (
        medicine_id     INTEGER NOT NULL,
        prescription_id TEXT NOT NULL,
        medicine_name   TEXT NOT NULL,
        dose            TEXT NOT NULL,
        time            TEXT NOT NULL,
        archived_at     TEXT NOT NULL,
        archived_by     TEXT NOT NULL,
        PRIMARY KEY (medicine_id, archived_at)
    );
""");
            stmt.executeUpdate("""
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
    );
""");

        }
    }
}
