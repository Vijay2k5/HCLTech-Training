CREATE TABLE lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(80) NOT NULL,
    total_capacity INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE slot_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(100) NOT NULL
);

CREATE TABLE slot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lot_id BIGINT NOT NULL,
    slot_type_id BIGINT NOT NULL,
    slot_code VARCHAR(20) NOT NULL,
    floor_level INT NOT NULL DEFAULT 0,
    has_fast_charger BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_lot_slot_code UNIQUE (lot_id, slot_code),
    CONSTRAINT fk_slot_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE CASCADE,
    CONSTRAINT fk_slot_type FOREIGN KEY (slot_type_id) REFERENCES slot_type(id)
);

CREATE TABLE rate_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lot_id BIGINT NOT NULL,
    slot_type_id BIGINT NOT NULL,
    hourly_rate DECIMAL(12, 2) NOT NULL,
    flat_daily_rate DECIMAL(12, 2) NOT NULL,
    monthly_pass_rate DECIMAL(12, 2) NOT NULL,
    overstay_hourly_penalty DECIMAL(12, 2) NOT NULL,
    effective_from DATETIME NOT NULL,
    CONSTRAINT uq_lot_slottype_effective UNIQUE (lot_id, slot_type_id, effective_from),
    CONSTRAINT fk_rate_lot FOREIGN KEY (lot_id) REFERENCES lot(id) ON DELETE CASCADE,
    CONSTRAINT fk_rate_slottype FOREIGN KEY (slot_type_id) REFERENCES slot_type(id)
);

-- Seed canonical 3NF slot types
INSERT INTO slot_type (code, description) VALUES
('CAR', 'Standard Four-Wheeler Parking Bay'),
('BIKE', 'Two-Wheeler Compact Bay'),
('EV', 'Electric Vehicle Charging Bay');