-- ============================================================
-- Smart Electricity & Water Usage Tracker - MySQL Setup Script
-- Run this script in MySQL Workbench if you want to inspect
-- or pre-create the database manually.
-- Note: The Java application also creates these tables
-- automatically on startup!
-- ============================================================

CREATE DATABASE IF NOT EXISTS utility_tracker_db;
USE utility_tracker_db;

-- 1. Households / Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    meter_number VARCHAR(50) NOT NULL UNIQUE,
    address VARCHAR(200) NOT NULL,
    household_size INT NOT NULL DEFAULT 4
);

-- 2. Tariff Rates Table (Configurable Slabs)
CREATE TABLE IF NOT EXISTS tariff_rates (
    utility_type VARCHAR(30) PRIMARY KEY,
    slab1_rate DOUBLE NOT NULL,
    slab2_rate DOUBLE NOT NULL,
    slab3_rate DOUBLE NOT NULL,
    fixed_charge DOUBLE NOT NULL
);

-- 3. Meter Readings Table
CREATE TABLE IF NOT EXISTS meter_readings (
    reading_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    utility_type VARCHAR(30) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    reading_date VARCHAR(10) NOT NULL,
    previous_reading DOUBLE NOT NULL,
    current_reading DOUBLE NOT NULL,
    units_consumed DOUBLE NOT NULL,
    extra_value DOUBLE NOT NULL DEFAULT 0,
    remarks VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Utility Bills Table
CREATE TABLE IF NOT EXISTS utility_bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    reading_id INT NOT NULL UNIQUE,
    user_id INT NOT NULL,
    utility_type VARCHAR(30) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    units_consumed DOUBLE NOT NULL,
    bill_amount DOUBLE NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    generated_date VARCHAR(10) NOT NULL,
    FOREIGN KEY (reading_id) REFERENCES meter_readings(reading_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Insert Statements
-- ============================================================
INSERT IGNORE INTO users (user_id, full_name, meter_number, address, household_size) VALUES
(1, 'Ramesh Sharma', 'MTR-1001', 'Flat 302, Green Park Residency', 4),
(2, 'Anita Verma', 'MTR-1002', 'House 14, Lakeview Colony', 3);

INSERT IGNORE INTO tariff_rates (utility_type, slab1_rate, slab2_rate, slab3_rate, fixed_charge) VALUES
('Electricity', 4.0, 6.5, 8.5, 50.0),
('Water', 12.0, 20.0, 30.0, 30.0);

-- Sample Electricity & Water Readings for User 1 (2026-06 to 2026-11)
INSERT IGNORE INTO meter_readings (reading_id, user_id, utility_type, billing_month, reading_date, previous_reading, current_reading, units_consumed, extra_value, remarks) VALUES
(1,  1, 'Electricity', '2026-06', '2026-06-28', 1000, 1210, 210, 3.5, 'Normal summer usage'),
(2,  1, 'Electricity', '2026-07', '2026-07-28', 1210, 1430, 220, 3.5, 'Monsoon fan & AC usage'),
(3,  1, 'Electricity', '2026-08', '2026-08-28', 1430, 1635, 205, 3.0, 'Moderate usage'),
(4,  1, 'Electricity', '2026-09', '2026-09-28', 1635, 1850, 215, 3.5, 'Regular appliances'),
(5,  1, 'Electricity', '2026-10', '2026-10-28', 1850, 2080, 230, 4.0, 'Festive lights'),
(6,  1, 'Electricity', '2026-11', '2026-11-14', 2080, 2430, 350, 5.5, 'High heater/geyser spike'),
(7,  1, 'Water',       '2026-06', '2026-06-28', 400,  418,  18,  4.0, 'Summer garden watering'),
(8,  1, 'Water',       '2026-07', '2026-07-28', 418,  434,  16,  4.0, 'Regular household usage'),
(9,  1, 'Water',       '2026-08', '2026-08-28', 434,  449,  15,  4.0, 'Rainy season normal'),
(10, 1, 'Water',       '2026-09', '2026-09-28', 449,  466,  17,  4.0, 'Regular usage'),
(11, 1, 'Water',       '2026-10', '2026-10-28', 466,  484,  18,  4.0, 'Festive cleaning'),
(12, 1, 'Water',       '2026-11', '2026-11-14', 484,  512,  28,  4.0, 'Possible pipe leakage spike');

-- ============================================================
-- Example Rich SQL Queries (JOIN, GROUP BY, SUM, AVG)
-- ============================================================

-- Query 1: Join users and bills to see household billing history
SELECT u.full_name, u.meter_number, b.utility_type, b.billing_month, b.units_consumed, b.bill_amount, b.payment_status
FROM utility_bills b
JOIN users u ON b.user_id = u.user_id
ORDER BY b.billing_month DESC;

-- Query 2: Total and Average consumption & spending per utility type
SELECT utility_type,
       COUNT(*) AS total_bills,
       SUM(units_consumed) AS total_units,
       ROUND(AVG(units_consumed), 2) AS avg_monthly_units,
       ROUND(SUM(bill_amount), 2) AS total_billed_amount
FROM utility_bills
GROUP BY utility_type;
