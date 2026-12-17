package tracker.dao;

import tracker.exception.DatabaseException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Unit 4: JDBC Database Connectivity
 * Manages connections to MySQL (primary) with automatic SQLite fallback
 * so the project works seamlessly both with MySQL Server and standalone.
 */
public class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static String dbMode = "MYSQL";
    private static String mysqlUrl = "jdbc:mysql://localhost:3306/utility_tracker_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static String mysqlUser = "root";
    private static String mysqlPassword = "root";
    private static String sqliteUrl = "jdbc:sqlite:utility_tracker.db";

    private static String activeDbLabel = "Not Connected";
    private static boolean usingSqliteFallback = false;

    static {
        loadProperties();
    }

    public static void loadProperties() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
            dbMode = props.getProperty("db.mode", "MYSQL").trim().toUpperCase();
            mysqlUrl = props.getProperty("mysql.url", mysqlUrl).trim();
            mysqlUser = props.getProperty("mysql.user", mysqlUser).trim();
            mysqlPassword = props.getProperty("mysql.password", mysqlPassword).trim();
            sqliteUrl = props.getProperty("sqlite.url", sqliteUrl).trim();
        } catch (IOException e) {
            System.out.println("Could not read db.properties, using defaults: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws DatabaseException {
        if ("MYSQL".equalsIgnoreCase(dbMode) && !usingSqliteFallback) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPassword);
                activeDbLabel = "MySQL (localhost:3306)";
                return conn;
            } catch (Exception ex) {
                System.out.println("MySQL not reachable (" + ex.getMessage() + "). Switching to SQLite fallback...");
                usingSqliteFallback = true;
                activeDbLabel = "SQLite (utility_tracker.db - Fallback)";
            }
        }

        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(sqliteUrl);
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            }
            if ("SQLITE".equalsIgnoreCase(dbMode)) {
                activeDbLabel = "SQLite (utility_tracker.db)";
            } else {
                activeDbLabel = "SQLite (utility_tracker.db - Fallback)";
            }
            return conn;
        } catch (ClassNotFoundException | SQLException e) {
            throw new DatabaseException("Failed to connect to database: " + e.getMessage(), e);
        }
    }

    public static String getActiveDbLabel() {
        return activeDbLabel;
    }

    public static String getDbMode() {
        return dbMode;
    }

    public static String getMysqlUser() {
        return mysqlUser;
    }

    public static void configureMySQL(String host, String port, String dbName, String user, String password)
            throws DatabaseException {
        String newUrl = "jdbc:mysql://" + host.trim() + ":" + port.trim() + "/" + dbName.trim()
                + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection testConn = DriverManager.getConnection(newUrl, user.trim(), password)) {
                // Connection test passed
            }
        } catch (Exception e) {
            throw new DatabaseException("MySQL connection test failed: " + e.getMessage(), e);
        }

        dbMode = "MYSQL";
        mysqlUrl = newUrl;
        mysqlUser = user.trim();
        mysqlPassword = password;
        usingSqliteFallback = false;
        activeDbLabel = "MySQL (" + host.trim() + ":" + port.trim() + ")";

        saveProperties();
        initializeDatabase();
    }

    public static void switchToSQLite() throws DatabaseException {
        dbMode = "SQLITE";
        usingSqliteFallback = false;
        activeDbLabel = "SQLite (utility_tracker.db)";
        saveProperties();
        initializeDatabase();
    }

    private static void saveProperties() throws DatabaseException {
        Properties props = new Properties();
        props.setProperty("db.mode", dbMode);
        props.setProperty("mysql.url", mysqlUrl);
        props.setProperty("mysql.user", mysqlUser);
        props.setProperty("mysql.password", mysqlPassword);
        props.setProperty("sqlite.url", sqliteUrl);

        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Database Configuration for Smart Electricity & Water Usage Tracker");
        } catch (IOException e) {
            throw new DatabaseException("Failed to save db.properties: " + e.getMessage(), e);
        }
    }

    public static void initializeDatabase() throws DatabaseException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            String product = conn.getMetaData().getDatabaseProductName().toLowerCase();
            boolean isMySQL = product.contains("mysql");

            String autoInc = isMySQL ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";

            // 1. Users / Households table
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "user_id " + autoInc + ", "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "meter_number VARCHAR(50) NOT NULL UNIQUE, "
                    + "address VARCHAR(200) NOT NULL, "
                    + "household_size INT NOT NULL DEFAULT 4"
                    + ")");

            // 2. Tariff rates table
            stmt.execute("CREATE TABLE IF NOT EXISTS tariff_rates ("
                    + "utility_type VARCHAR(30) PRIMARY KEY, "
                    + "slab1_rate DOUBLE NOT NULL, "
                    + "slab2_rate DOUBLE NOT NULL, "
                    + "slab3_rate DOUBLE NOT NULL, "
                    + "fixed_charge DOUBLE NOT NULL"
                    + ")");

            // 3. Meter readings table
            stmt.execute("CREATE TABLE IF NOT EXISTS meter_readings ("
                    + "reading_id " + autoInc + ", "
                    + "user_id INT NOT NULL, "
                    + "utility_type VARCHAR(30) NOT NULL, "
                    + "billing_month VARCHAR(7) NOT NULL, "
                    + "reading_date VARCHAR(10) NOT NULL, "
                    + "previous_reading DOUBLE NOT NULL, "
                    + "current_reading DOUBLE NOT NULL, "
                    + "units_consumed DOUBLE NOT NULL, "
                    + "extra_value DOUBLE NOT NULL DEFAULT 0, "
                    + "remarks VARCHAR(255), "
                    + "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
                    + ")");

            // 4. Utility bills table
            stmt.execute("CREATE TABLE IF NOT EXISTS utility_bills ("
                    + "bill_id " + autoInc + ", "
                    + "reading_id INT NOT NULL UNIQUE, "
                    + "user_id INT NOT NULL, "
                    + "utility_type VARCHAR(30) NOT NULL, "
                    + "billing_month VARCHAR(7) NOT NULL, "
                    + "units_consumed DOUBLE NOT NULL, "
                    + "bill_amount DOUBLE NOT NULL, "
                    + "payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID', "
                    + "generated_date VARCHAR(10) NOT NULL, "
                    + "FOREIGN KEY (reading_id) REFERENCES meter_readings(reading_id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
                    + ")");

            seedDefaultTariffs(conn);
            seedSampleDataIfEmpty(conn);

        } catch (SQLException e) {
            throw new DatabaseException("Database initialization failed: " + e.getMessage(), e);
        }
    }

    private static void seedDefaultTariffs(Connection conn) throws SQLException {
        int count = 0;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tariff_rates")) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        if (count == 0) {
            String sql = "INSERT INTO tariff_rates (utility_type, slab1_rate, slab2_rate, slab3_rate, fixed_charge) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "Electricity");
                ps.setDouble(2, 4.0);
                ps.setDouble(3, 6.5);
                ps.setDouble(4, 8.5);
                ps.setDouble(5, 50.0);
                ps.executeUpdate();

                ps.setString(1, "Water");
                ps.setDouble(2, 12.0);
                ps.setDouble(3, 20.0);
                ps.setDouble(4, 30.0);
                ps.setDouble(5, 30.0);
                ps.executeUpdate();
            }
        }
    }

    private static void seedSampleDataIfEmpty(Connection conn) throws SQLException {
        int userCount = 0;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next()) {
                userCount = rs.getInt(1);
            }
        }
        if (userCount > 0) {
            return;
        }

        // Insert 2 sample households
        int user1Id = insertSampleUser(conn, "Ramesh Sharma", "MTR-1001", "Flat 302, Green Park Residency", 4);
        int user2Id = insertSampleUser(conn, "Anita Verma", "MTR-1002", "House 14, Lakeview Colony", 3);

        // 6 months of Electricity & Water data for User 1 (with an intentional spike in 2026-11)
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-06", "2026-06-28", 1000, 1210, 3.5, "Normal summer usage", 1165.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-07", "2026-07-28", 1210, 1430, 3.5, "Monsoon fan & AC usage", 1230.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-08", "2026-08-28", 1430, 1635, 3.0, "Moderate usage", 1132.5, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-09", "2026-09-28", 1635, 1850, 3.5, "Regular appliances", 1197.5, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-10", "2026-10-28", 1850, 2080, 4.0, "Festive lights", 1295.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Electricity", "2026-11", "2026-11-14", 2080, 2430, 5.5, "High heater/geyser spike", 2175.0, "UNPAID");

        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-06", "2026-06-28", 400, 418, 4.0, "Summer garden watering", 270.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-07", "2026-07-28", 418, 434, 4.0, "Regular household usage", 230.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-08", "2026-08-28", 434, 449, 4.0, "Rainy season normal", 210.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-09", "2026-09-28", 449, 466, 4.0, "Regular usage", 250.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-10", "2026-10-28", 466, 484, 4.0, "Festive cleaning", 270.0, "PAID");
        insertSampleReadingAndBill(conn, user1Id, "Water", "2026-11", "2026-11-14", 484, 512, 4.0, "Possible pipe leakage spike", 470.0, "UNPAID");

        // 3 months of data for User 2
        insertSampleReadingAndBill(conn, user2Id, "Electricity", "2026-09", "2026-09-28", 500, 650, 2.5, "Normal usage", 775.0, "PAID");
        insertSampleReadingAndBill(conn, user2Id, "Electricity", "2026-10", "2026-10-28", 650, 810, 2.5, "Normal usage", 840.0, "PAID");
        insertSampleReadingAndBill(conn, user2Id, "Electricity", "2026-11", "2026-11-14", 810, 990, 3.0, "Winter geyser usage", 970.0, "UNPAID");

        insertSampleReadingAndBill(conn, user2Id, "Water", "2026-09", "2026-09-28", 200, 212, 3.0, "Normal usage", 174.0, "PAID");
        insertSampleReadingAndBill(conn, user2Id, "Water", "2026-10", "2026-10-28", 212, 225, 3.0, "Normal usage", 186.0, "PAID");
        insertSampleReadingAndBill(conn, user2Id, "Water", "2026-11", "2026-11-14", 225, 240, 3.0, "Regular usage", 210.0, "UNPAID");
    }

    private static int insertSampleUser(Connection conn, String name, String meter, String address, int size) throws SQLException {
        String sql = "INSERT INTO users (full_name, meter_number, address, household_size) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, meter);
            ps.setString(3, address);
            ps.setInt(4, size);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 1;
    }

    private static void insertSampleReadingAndBill(Connection conn, int userId, String type, String month,
                                                   String date, double prev, double curr, double extraVal,
                                                   String remarks, double billAmount, String status) throws SQLException {
        double units = curr - prev;
        int readingId = 0;

        String sqlReading = "INSERT INTO meter_readings (user_id, utility_type, billing_month, reading_date, previous_reading, current_reading, units_consumed, extra_value, remarks) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlReading, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setString(3, month);
            ps.setString(4, date);
            ps.setDouble(5, prev);
            ps.setDouble(6, curr);
            ps.setDouble(7, units);
            ps.setDouble(8, extraVal);
            ps.setString(9, remarks);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    readingId = keys.getInt(1);
                }
            }
        }

        String sqlBill = "INSERT INTO utility_bills (reading_id, user_id, utility_type, billing_month, units_consumed, bill_amount, payment_status, generated_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlBill)) {
            ps.setInt(1, readingId);
            ps.setInt(2, userId);
            ps.setString(3, type);
            ps.setString(4, month);
            ps.setDouble(5, units);
            ps.setDouble(6, billAmount);
            ps.setString(7, status);
            ps.setString(8, date);
            ps.executeUpdate();
        }
    }
}
