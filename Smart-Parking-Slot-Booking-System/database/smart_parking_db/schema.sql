-- ============================================================================
-- JFS-23: Smart Parking Slot Booking System - 3NF Database Schema (MySQL 8.0)
-- ============================================================================

DROP DATABASE IF EXISTS smart_parking_db;
CREATE DATABASE smart_parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_parking_db;

-- 1. Users (Admin, Lot Operator, Driver)
CREATE TABLE app_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ROLE_ADMIN', 'ROLE_OPERATOR', 'ROLE_DRIVER') NOT NULL,
    phone VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Vehicles registered by Drivers
CREATE TABLE vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_category ENUM('CAR', 'BIKE', 'EV') NOT NULL,
    model VARCHAR(80) NOT NULL,
    CONSTRAINT chk_plate_format CHECK (plate_number REGEXP '^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$'),
    CONSTRAINT fk_vehicle_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE
);

-- 3. Parking Lots managed by Lot Operators
CREATE TABLE lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(80) NOT NULL,
    total_capacity INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_lot_capacity CHECK (total_capacity > 0),
    CONSTRAINT fk_lot_operator FOREIGN KEY (operator_id) REFERENCES app_user(id) ON DELETE RESTRICT
);

-- 4. Lookup table for Slot Types (3NF normalization)
CREATE TABLE slot_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code ENUM('CAR', 'BIKE', 'EV') NOT NULL UNIQUE,
    description VARCHAR(100) NOT NULL
);

-- 5. Individual Parking Slots inside a Lot
CREATE TABLE slot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lot_id BIGINT NOT NULL,
    slot_type_id BIGINT NOT NULL,
    slot_code VARCHAR(20) NOT NULL,
    floor_level INT NOT NULL DEFAULT 0,
    status ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_lot_slot_code UNIQUE (lot_id, slot_code),
    CONSTRAINT fk_slot_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE CASCADE,
    CONSTRAINT fk_slot_type FOREIGN KEY (slot_type_id) REFERENCES slot_type(id) ON DELETE RESTRICT
);

-- 6. Rate Cards per Lot and Slot Type (Monetary values in DECIMAL(12,2))
CREATE TABLE rate_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lot_id BIGINT NOT NULL,
    slot_type_id BIGINT NOT NULL,
    hourly_rate DECIMAL(12, 2) NOT NULL,
    flat_daily_rate DECIMAL(12, 2) NOT NULL,
    monthly_pass_rate DECIMAL(12, 2) NOT NULL,
    overstay_hourly_penalty DECIMAL(12, 2) NOT NULL,
    effective_from DATETIME NOT NULL,
    CONSTRAINT chk_rates_non_negative CHECK (
        hourly_rate >= 0 AND flat_daily_rate >= 0 AND monthly_pass_rate >= 0 AND overstay_hourly_penalty >= 0
    ),
    CONSTRAINT uq_lot_slottype_effective UNIQUE (lot_id, slot_type_id, effective_from),
    CONSTRAINT fk_rate_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE CASCADE,
    CONSTRAINT fk_rate_slottype FOREIGN KEY (slot_type_id) REFERENCES slot_type(id) ON DELETE RESTRICT
);

-- 7. Monthly Passes
CREATE TABLE pass (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    driver_id BIGINT NOT NULL,
    lot_id BIGINT NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    slot_type_id BIGINT NOT NULL,
    valid_from DATETIME NOT NULL,
    valid_until DATETIME NOT NULL,
    amount_paid DECIMAL(12, 2) NOT NULL,
    status ENUM('ACTIVE', 'EXPIRED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_pass_window CHECK (valid_until > valid_from),
    CONSTRAINT chk_pass_amount CHECK (amount_paid >= 0),
    CONSTRAINT fk_pass_driver FOREIGN KEY (driver_id) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_pass_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE RESTRICT,
    CONSTRAINT fk_pass_slottype FOREIGN KEY (slot_type_id) REFERENCES slot_type(id) ON DELETE RESTRICT
);

-- 8. Advance Slot Bookings (All timestamps stored in UTC)
CREATE TABLE booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_ref VARCHAR(36) NOT NULL UNIQUE,
    driver_id BIGINT NOT NULL,
    lot_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    estimated_amount DECIMAL(12, 2) NOT NULL,
    status ENUM('CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED', 'NO_SHOW') NOT NULL DEFAULT 'CONFIRMED',
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_booking_window CHECK (end_time > start_time),
    CONSTRAINT chk_booking_amount CHECK (estimated_amount >= 0),
    CONSTRAINT fk_booking_driver FOREIGN KEY (driver_id) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_slot FOREIGN KEY (slot_id) REFERENCES slot(id) ON DELETE RESTRICT
);

-- 9. Physical Gate Entry & Exit Logs (Supports both booked & walk-in vehicles)
CREATE TABLE entry_exit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NULL,
    lot_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME NULL,
    overstay_minutes INT NOT NULL DEFAULT 0,
    total_fee DECIMAL(12, 2) NULL,
    recorded_by_operator_id BIGINT NOT NULL,
    CONSTRAINT chk_exit_after_entry CHECK (exit_time IS NULL OR exit_time >= entry_time),
    CONSTRAINT chk_overstay_non_negative CHECK (overstay_minutes >= 0),
    CONSTRAINT fk_ee_booking FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE SET NULL,
    CONSTRAINT fk_ee_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ee_slot FOREIGN KEY (slot_id) REFERENCES slot(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ee_operator FOREIGN KEY (recorded_by_operator_id) REFERENCES app_user(id) ON DELETE RESTRICT
);

-- 10. Payment Transactions
CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
    booking_id BIGINT NULL,
    pass_id BIGINT NULL,
    entry_exit_id BIGINT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method ENUM('UPI', 'CARD', 'WALLET', 'CASH') NOT NULL,
    payment_status ENUM('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    paid_at DATETIME NULL,
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT fk_pay_booking FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE SET NULL,
    CONSTRAINT fk_pay_pass FOREIGN KEY (pass_id) REFERENCES pass(id) ON DELETE SET NULL,
    CONSTRAINT fk_pay_entry_exit FOREIGN KEY (entry_exit_id) REFERENCES entry_exit(id) ON DELETE SET NULL
);

-- ============================================================================
-- INDEXES (Justified by overlap checks, gate lookups, and reporting queries)
-- ============================================================================
CREATE INDEX idx_booking_slot_window ON booking (slot_id, status, start_time, end_time);
CREATE INDEX idx_entry_exit_lot_time ON entry_exit (lot_id, entry_time);
CREATE INDEX idx_pass_plate_validity ON pass (vehicle_plate, status, valid_until);

-- ============================================================================
-- REPORTING VIEW (Daily Occupancy & Revenue per Lot)
-- ============================================================================
CREATE VIEW vw_lot_daily_revenue AS
SELECT
    l.id AS lot_id,
    l.name AS lot_name,
    l.city,
    DATE(ee.entry_time) AS operating_date,
    COUNT(ee.id) AS total_sessions,
    SUM(CASE WHEN ee.exit_time IS NULL THEN 1 ELSE 0 END) AS active_vehicles,
    COALESCE(SUM(ee.total_fee), 0.00) AS total_revenue
FROM lot l
LEFT JOIN entry_exit ee ON l.id = ee.lot_id
GROUP BY l.id, l.name, l.city, DATE(ee.entry_time);