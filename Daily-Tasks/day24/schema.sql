-- ============================================================================
-- Assessment 2 (Day 24) - DDL Schema, Constraints, Indexes & Reporting View
-- ============================================================================

DROP DATABASE IF EXISTS hcl_a2_parking_db;
CREATE DATABASE hcl_a2_parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hcl_a2_parking_db;

-- 1. Users / Customers
CREATE TABLE app_users (
    user_id INT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NULL,
    user_role ENUM('DRIVER', 'OPERATOR', 'ADMIN') NOT NULL DEFAULT 'DRIVER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Parking Zones / Facilities
CREATE TABLE parking_zones (
    zone_id INT PRIMARY KEY,
    zone_code VARCHAR(15) NOT NULL UNIQUE,
    zone_name VARCHAR(100) NOT NULL,
    city VARCHAR(60) NOT NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL CHECK (hourly_rate > 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. Individual Parking Slots (1:N from parking_zones)
CREATE TABLE parking_slots (
    slot_id INT PRIMARY KEY,
    zone_id INT NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    slot_type ENUM('COMPACT', 'SUV', 'EV_CHARGING') NOT NULL DEFAULT 'COMPACT',
    status ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT uq_zone_slot UNIQUE (zone_id, slot_number),
    CONSTRAINT fk_slot_zone FOREIGN KEY (zone_id)
        REFERENCES parking_zones(zone_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- 4. Slot Bookings (M:N resolved between app_users and parking_slots)
CREATE TABLE bookings (
    booking_id INT PRIMARY KEY,
    user_id INT NOT NULL,
    slot_id INT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    booking_status ENUM('CONFIRMED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
    CONSTRAINT chk_booking_time CHECK (end_time > start_time),
    CONSTRAINT fk_book_user FOREIGN KEY (user_id)
        REFERENCES app_users(user_id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_book_slot FOREIGN KEY (slot_id)
        REFERENCES parking_slots(slot_id)
        ON DELETE SET NULL
);

-- 5. Payments (1:1 / 1:N child of bookings with ON DELETE CASCADE)
CREATE TABLE payments (
    payment_id INT PRIMARY KEY,
    booking_id INT NOT NULL,
    paid_amount DECIMAL(10, 2) NOT NULL CHECK (paid_amount > 0),
    payment_mode ENUM('UPI', 'CARD', 'WALLET') NOT NULL,
    payment_status ENUM('SUCCESS', 'FAILED', 'REFUNDED') NOT NULL,
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_booking FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id)
        ON DELETE CASCADE
);

-- ============================================================================
-- Justified Indexes (Criterion 6 - 10 Marks)
-- ============================================================================

-- Index 1: Accelerates user booking history filtered by user_id & booking_status and sorted by start_time
CREATE INDEX idx_bookings_user_status_time
    ON bookings (user_id, booking_status, start_time);

-- Index 2: Accelerates availability lookups per zone and slot_type
CREATE INDEX idx_slots_zone_type_status
    ON parking_slots (zone_id, slot_type, status);

-- ============================================================================
-- Reporting View (Criterion 6 - 10 Marks)
-- ============================================================================

CREATE OR REPLACE VIEW vw_zone_revenue_report AS
SELECT z.zone_id,
       z.zone_code,
       z.zone_name,
       z.city,
       COUNT(DISTINCT b.booking_id) AS completed_bookings,
       COALESCE(SUM(p.paid_amount), 0.00) AS collected_revenue,
       ROUND(COALESCE(AVG(p.paid_amount), 0.00), 2) AS avg_ticket_value
FROM parking_zones z
LEFT JOIN parking_slots s ON z.zone_id = s.zone_id
LEFT JOIN bookings b ON s.slot_id = b.slot_id AND b.booking_status = 'COMPLETED'
LEFT JOIN payments p ON b.booking_id = p.booking_id AND p.payment_status = 'SUCCESS'
GROUP BY z.zone_id, z.zone_code, z.zone_name, z.city;