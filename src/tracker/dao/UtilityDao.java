package tracker.dao;

import tracker.exception.DatabaseException;
import tracker.model.ElectricityReading;
import tracker.model.ElectricityUtility;
import tracker.model.MeterReading;
import tracker.model.User;
import tracker.model.Utility;
import tracker.model.UtilityBill;
import tracker.model.WaterReading;
import tracker.model.WaterUtility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * Unit 4: JDBC CRUD, SQL Aggregation, ArrayList, HashMap, Collections
 * Unit 5: Implements Generic Repository<MeterReading>
 *
 * Handles all database operations for users, readings, bills, and tariff rates.
 */
public class UtilityDao implements Repository<MeterReading> {

    @Override
    public void add(MeterReading reading) throws DatabaseException {
        double billAmount = calculateStandardBill(reading.getUtilityType(), reading.getUnitsConsumed());
        addReadingWithBill(reading, billAmount);
    }

    public void addReadingWithBill(MeterReading reading, double billAmount) throws DatabaseException {
        String insertReadingSql = "INSERT INTO meter_readings "
                + "(user_id, utility_type, billing_month, reading_date, previous_reading, current_reading, units_consumed, extra_value, remarks) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertBillSql = "INSERT INTO utility_bills "
                + "(reading_id, user_id, utility_type, billing_month, units_consumed, bill_amount, payment_status, generated_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            double extraVal = extractExtraValue(reading);

            try (PreparedStatement ps = conn.prepareStatement(insertReadingSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, reading.getUserId());
                ps.setString(2, reading.getUtilityType());
                ps.setString(3, reading.getBillingMonth());
                ps.setString(4, reading.getReadingDate().toString());
                ps.setDouble(5, reading.getPreviousReading());
                ps.setDouble(6, reading.getCurrentReading());
                ps.setDouble(7, reading.getUnitsConsumed());
                ps.setDouble(8, extraVal);
                ps.setString(9, reading.getRemarks());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        reading.setReadingId(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement psBill = conn.prepareStatement(insertBillSql)) {
                psBill.setInt(1, reading.getReadingId());
                psBill.setInt(2, reading.getUserId());
                psBill.setString(3, reading.getUtilityType());
                psBill.setString(4, reading.getBillingMonth());
                psBill.setDouble(5, reading.getUnitsConsumed());
                psBill.setDouble(6, Math.round(billAmount * 100.0) / 100.0);
                psBill.setString(7, "UNPAID");
                psBill.setString(8, LocalDate.now().toString());
                psBill.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error adding meter reading: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(MeterReading reading) throws DatabaseException {
        double billAmount = calculateStandardBill(reading.getUtilityType(), reading.getUnitsConsumed());
        updateReadingWithBill(reading, billAmount);
    }

    public void updateReadingWithBill(MeterReading reading, double billAmount) throws DatabaseException {
        String updateReadingSql = "UPDATE meter_readings SET "
                + "utility_type = ?, billing_month = ?, reading_date = ?, "
                + "previous_reading = ?, current_reading = ?, units_consumed = ?, "
                + "extra_value = ?, remarks = ? WHERE reading_id = ?";

        String updateBillSql = "UPDATE utility_bills SET "
                + "utility_type = ?, billing_month = ?, units_consumed = ?, bill_amount = ? "
                + "WHERE reading_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            double extraVal = extractExtraValue(reading);

            try (PreparedStatement ps = conn.prepareStatement(updateReadingSql)) {
                ps.setString(1, reading.getUtilityType());
                ps.setString(2, reading.getBillingMonth());
                ps.setString(3, reading.getReadingDate().toString());
                ps.setDouble(4, reading.getPreviousReading());
                ps.setDouble(5, reading.getCurrentReading());
                ps.setDouble(6, reading.getUnitsConsumed());
                ps.setDouble(7, extraVal);
                ps.setString(8, reading.getRemarks());
                ps.setInt(9, reading.getReadingId());
                ps.executeUpdate();
            }

            try (PreparedStatement psBill = conn.prepareStatement(updateBillSql)) {
                psBill.setString(1, reading.getUtilityType());
                psBill.setString(2, reading.getBillingMonth());
                psBill.setDouble(3, reading.getUnitsConsumed());
                psBill.setDouble(4, Math.round(billAmount * 100.0) / 100.0);
                psBill.setInt(5, reading.getReadingId());
                psBill.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error updating meter reading: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int readingId) throws DatabaseException {
        String deleteBillSql = "DELETE FROM utility_bills WHERE reading_id = ?";
        String deleteReadingSql = "DELETE FROM meter_readings WHERE reading_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psBill = conn.prepareStatement(deleteBillSql)) {
                psBill.setInt(1, readingId);
                psBill.executeUpdate();
            }
            try (PreparedStatement psRead = conn.prepareStatement(deleteReadingSql)) {
                psRead.setInt(1, readingId);
                psRead.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting meter reading: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MeterReading> getAll() throws DatabaseException {
        ArrayList<MeterReading> list = new ArrayList<>();
        String sql = "SELECT * FROM meter_readings ORDER BY reading_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToReading(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching all readings: " + e.getMessage(), e);
        }

        Collections.sort(list);
        return list;
    }

    public ArrayList<MeterReading> getReadingsByUser(int userId) throws DatabaseException {
        ArrayList<MeterReading> list = new ArrayList<>();
        String sql = "SELECT * FROM meter_readings WHERE user_id = ? ORDER BY reading_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToReading(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading readings for user: " + e.getMessage(), e);
        }

        Collections.sort(list);
        return list;
    }

    public ArrayList<MeterReading> searchReadings(int userId, String utilityFilter, String monthFilter)
            throws DatabaseException {
        ArrayList<MeterReading> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM meter_readings WHERE user_id = ?");

        boolean filterType = utilityFilter != null && !"All".equalsIgnoreCase(utilityFilter);
        boolean filterMonth = monthFilter != null && !monthFilter.trim().isEmpty();

        if (filterType) {
            sql.append(" AND utility_type = ?");
        }
        if (filterMonth) {
            sql.append(" AND billing_month LIKE ?");
        }
        sql.append(" ORDER BY reading_date ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setInt(idx++, userId);
            if (filterType) {
                ps.setString(idx++, utilityFilter);
            }
            if (filterMonth) {
                ps.setString(idx, "%" + monthFilter.trim() + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToReading(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching readings: " + e.getMessage(), e);
        }

        return list;
    }

    public ArrayList<UtilityBill> getBillsByUser(int userId) throws DatabaseException {
        ArrayList<UtilityBill> bills = new ArrayList<>();
        String sql = "SELECT * FROM utility_bills WHERE user_id = ? ORDER BY billing_month DESC, bill_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UtilityBill bill = new UtilityBill(
                            rs.getInt("bill_id"),
                            rs.getInt("reading_id"),
                            rs.getInt("user_id"),
                            rs.getString("utility_type"),
                            rs.getString("billing_month"),
                            rs.getDouble("units_consumed"),
                            rs.getDouble("bill_amount"),
                            rs.getString("payment_status"),
                            LocalDate.parse(rs.getString("generated_date"))
                    );
                    bills.add(bill);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading bills: " + e.getMessage(), e);
        }

        return bills;
    }

    public void updateBillStatus(int billId, String newStatus) throws DatabaseException {
        String sql = "UPDATE utility_bills SET payment_status = ? WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, billId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating bill payment status: " + e.getMessage(), e);
        }
    }

    public ArrayList<User> getAllUsers() throws DatabaseException {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("meter_number"),
                        rs.getString("address"),
                        rs.getInt("household_size")
                );
                users.add(user);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading households: " + e.getMessage(), e);
        }

        return users;
    }

    public User addUser(User user) throws DatabaseException {
        String sql = "INSERT INTO users (full_name, meter_number, address, household_size) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getMeterNumber());
            ps.setString(3, user.getAddress());
            ps.setInt(4, user.getHouseholdSize());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new DatabaseException("Error adding household (check if meter number is unique): " + e.getMessage(), e);
        }
    }

    public ElectricityUtility getElectricityUtility() throws DatabaseException {
        String sql = "SELECT * FROM tariff_rates WHERE utility_type = 'Electricity'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new ElectricityUtility(
                        rs.getDouble("slab1_rate"),
                        rs.getDouble("slab2_rate"),
                        rs.getDouble("slab3_rate"),
                        rs.getDouble("fixed_charge")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading electricity tariff: " + e.getMessage(), e);
        }
        return new ElectricityUtility();
    }

    public WaterUtility getWaterUtility() throws DatabaseException {
        String sql = "SELECT * FROM tariff_rates WHERE utility_type = 'Water'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new WaterUtility(
                        rs.getDouble("slab1_rate"),
                        rs.getDouble("slab2_rate"),
                        rs.getDouble("slab3_rate"),
                        rs.getDouble("fixed_charge")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading water tariff: " + e.getMessage(), e);
        }
        return new WaterUtility();
    }

    public void updateTariffRate(String utilityType, double slab1, double slab2, double slab3, double fixedCharge)
            throws DatabaseException {
        String sql = "UPDATE tariff_rates SET slab1_rate = ?, slab2_rate = ?, slab3_rate = ?, fixed_charge = ? WHERE utility_type = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, slab1);
            ps.setDouble(2, slab2);
            ps.setDouble(3, slab3);
            ps.setDouble(4, fixedCharge);
            ps.setString(5, utilityType);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating tariff rates: " + e.getMessage(), e);
        }
    }

    /**
     * Unit 2: Polymorphism (Dynamic Method Dispatch)
     * Picks ElectricityUtility or WaterUtility at runtime and calls calculateBill().
     */
    public double calculateStandardBill(String utilityType, double units) throws DatabaseException {
        Utility utility;
        if ("Electricity".equalsIgnoreCase(utilityType)) {
            utility = getElectricityUtility();
        } else {
            utility = getWaterUtility();
        }
        return utility.calculateBill(units);
    }

    /**
     * Unit 4: HashMap + SQL GROUP BY Aggregation
     * Returns month-wise total units consumed for a given utility type.
     */
    public HashMap<String, Double> getMonthlyUsageMap(int userId, String utilityType) throws DatabaseException {
        HashMap<String, Double> map = new HashMap<>();
        String sql = "SELECT billing_month, SUM(units_consumed) AS total_units "
                + "FROM meter_readings WHERE user_id = ? AND utility_type = ? "
                + "GROUP BY billing_month ORDER BY billing_month ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, utilityType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("billing_month"), rs.getDouble("total_units"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error aggregating monthly usage: " + e.getMessage(), e);
        }

        return map;
    }

    /**
     * Unit 4: HashMap + SQL GROUP BY Aggregation
     * Returns total billed amount split by utility category ("Electricity" vs "Water").
     */
    public HashMap<String, Double> getCategoryCostMap(int userId) throws DatabaseException {
        HashMap<String, Double> map = new HashMap<>();
        String sql = "SELECT utility_type, SUM(bill_amount) AS total_cost "
                + "FROM utility_bills WHERE user_id = ? GROUP BY utility_type";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("utility_type"), rs.getDouble("total_cost"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error aggregating category cost: " + e.getMessage(), e);
        }

        return map;
    }

    /**
     * Unit 4: Collections.max() with Comparator
     * Finds the meter reading with the highest units consumed.
     */
    public MeterReading getPeakReading(List<MeterReading> readings) {
        if (readings == null || readings.isEmpty()) {
            return null;
        }
        return Collections.max(readings, new Comparator<MeterReading>() {
            @Override
            public int compare(MeterReading r1, MeterReading r2) {
                return Double.compare(r1.getUnitsConsumed(), r2.getUnitsConsumed());
            }
        });
    }

    private MeterReading mapRowToReading(ResultSet rs) throws SQLException {
        int id = rs.getInt("reading_id");
        int userId = rs.getInt("user_id");
        String type = rs.getString("utility_type");
        String month = rs.getString("billing_month");
        LocalDate date = LocalDate.parse(rs.getString("reading_date"));
        double prev = rs.getDouble("previous_reading");
        double curr = rs.getDouble("current_reading");
        double units = rs.getDouble("units_consumed");
        double extraVal = rs.getDouble("extra_value");
        String remarks = rs.getString("remarks");

        if ("Electricity".equalsIgnoreCase(type)) {
            return new ElectricityReading(id, userId, month, date, prev, curr, units, extraVal, remarks);
        } else {
            return new WaterReading(id, userId, month, date, prev, curr, units, (int) extraVal, remarks);
        }
    }

    private double extractExtraValue(MeterReading reading) {
        if (reading instanceof ElectricityReading) {
            return ((ElectricityReading) reading).getLoadKw();
        } else if (reading instanceof WaterReading) {
            return ((WaterReading) reading).getFamilyMembers();
        }
        return 0;
    }
}
