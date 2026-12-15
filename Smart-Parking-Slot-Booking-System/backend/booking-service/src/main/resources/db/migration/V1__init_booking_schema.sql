CREATE TABLE pass (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    driver_id BIGINT NOT NULL,
    lot_id BIGINT NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    slot_type_code VARCHAR(20) NOT NULL,
    valid_from DATETIME NOT NULL,
    valid_until DATETIME NOT NULL,
    amount_paid DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_ref VARCHAR(36) NOT NULL UNIQUE,
    driver_id BIGINT NOT NULL,
    lot_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    slot_type_code VARCHAR(20) NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    pricing_mode VARCHAR(20) NOT NULL DEFAULT 'HOURLY',
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    estimated_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE entry_exit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NULL,
    lot_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    slot_type_code VARCHAR(20) NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME NULL,
    overstay_minutes INT NOT NULL DEFAULT 0,
    total_fee DECIMAL(12, 2) NULL,
    recorded_by_operator_id BIGINT NOT NULL,
    CONSTRAINT fk_ee_booking FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE SET NULL
);

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(64) NOT NULL UNIQUE,
    booking_id BIGINT NULL,
    pass_id BIGINT NULL,
    entry_exit_id BIGINT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_booking FOREIGN KEY (booking_id) REFERENCES booking(id) ON DELETE SET NULL,
    CONSTRAINT fk_pay_pass FOREIGN KEY (pass_id) REFERENCES pass(id) ON DELETE SET NULL,
    CONSTRAINT fk_pay_ee FOREIGN KEY (entry_exit_id) REFERENCES entry_exit(id) ON DELETE SET NULL
);

CREATE INDEX idx_booking_slot_window ON booking (slot_id, status, start_time, end_time);
CREATE INDEX idx_entry_exit_lot_time ON entry_exit (lot_id, entry_time);
CREATE INDEX idx_pass_plate_validity ON pass (vehicle_plate, status, valid_until);