USE parking_lot_db;

INSERT IGNORE INTO lot (id, operator_id, name, address, city, total_capacity, is_active) VALUES
(1, 2, 'Tidel Tech Park Plaza', 'OMR Taramani', 'Chennai', 100, TRUE),
(2, 2, 'Anna Nagar Tower Hub', '2nd Avenue', 'Chennai', 60, TRUE),
(3, 3, 'Meenakshi Central Parking', 'West Masi Street', 'Madurai', 80, TRUE),
(4, 4, 'Indiranagar Metro Lot', '100 Feet Road', 'Bengaluru', 50, TRUE);

INSERT IGNORE INTO slot (id, lot_id, slot_type_id, slot_code, floor_level, has_fast_charger, status, version) VALUES
-- Lot 1: Tidel Tech Park Plaza (8 slots)
(1, 1, 1, 'C-101', 1, FALSE, 'OCCUPIED', 0),
(2, 1, 1, 'C-102', 1, FALSE, 'AVAILABLE', 0),
(3, 1, 1, 'C-103', 1, FALSE, 'AVAILABLE', 0),
(4, 1, 1, 'C-104', 2, FALSE, 'AVAILABLE', 0),
(5, 1, 2, 'B-101', 0, FALSE, 'AVAILABLE', 0),
(6, 1, 2, 'B-102', 0, FALSE, 'AVAILABLE', 0),
(7, 1, 3, 'EV-101', 1, TRUE, 'OCCUPIED', 0),
(8, 1, 3, 'EV-102', 1, TRUE, 'AVAILABLE', 0),
-- Lot 2: Anna Nagar Tower Hub (5 slots)
(9, 2, 1, 'C-201', 1, FALSE, 'AVAILABLE', 0),
(10, 2, 1, 'C-202', 1, FALSE, 'AVAILABLE', 0),
(11, 2, 2, 'B-201', 0, FALSE, 'AVAILABLE', 0),
(12, 2, 3, 'EV-201', 1, TRUE, 'AVAILABLE', 0),
(13, 2, 3, 'EV-202', 1, FALSE, 'AVAILABLE', 0),
-- Lot 3: Meenakshi Central Parking (5 slots)
(14, 3, 1, 'C-301', 0, FALSE, 'AVAILABLE', 0),
(15, 3, 1, 'C-302', 0, FALSE, 'AVAILABLE', 0),
(16, 3, 2, 'B-301', 0, FALSE, 'AVAILABLE', 0),
(17, 3, 2, 'B-302', 0, FALSE, 'MAINTENANCE', 0),
(18, 3, 3, 'EV-301', 0, TRUE, 'AVAILABLE', 0),
-- Lot 4: Indiranagar Metro Lot (6 slots)
(19, 4, 1, 'C-401', 1, FALSE, 'AVAILABLE', 0),
(20, 4, 1, 'C-402', 1, FALSE, 'AVAILABLE', 0),
(21, 4, 2, 'B-401', 0, FALSE, 'AVAILABLE', 0),
(22, 4, 2, 'B-402', 0, FALSE, 'AVAILABLE', 0),
(23, 4, 3, 'EV-401', 1, TRUE, 'AVAILABLE', 0),
(24, 4, 3, 'EV-402', 1, TRUE, 'AVAILABLE', 0);

INSERT IGNORE INTO rate_card (id, lot_id, slot_type_id, hourly_rate, flat_daily_rate, monthly_pass_rate, overstay_hourly_penalty, effective_from) VALUES
-- Lot 1
(1, 1, 1, 60.00, 350.00, 4500.00, 90.00, '2026-01-01 00:00:00'),
(2, 1, 2, 20.00, 120.00, 1500.00, 30.00, '2026-01-01 00:00:00'),
(3, 1, 3, 95.00, 550.00, 6500.00, 140.00, '2026-01-01 00:00:00'),
-- Lot 2
(4, 2, 1, 50.00, 300.00, 4000.00, 75.00, '2026-01-01 00:00:00'),
(5, 2, 2, 15.00, 100.00, 1200.00, 25.00, '2026-01-01 00:00:00'),
(6, 2, 3, 85.00, 500.00, 6000.00, 125.00, '2026-01-01 00:00:00'),
-- Lot 3
(7, 3, 1, 40.00, 250.00, 3000.00, 60.00, '2026-01-01 00:00:00'),
(8, 3, 2, 10.00, 80.00, 900.00, 15.00, '2026-01-01 00:00:00'),
(9, 3, 3, 70.00, 420.00, 5000.00, 105.00, '2026-01-01 00:00:00'),
-- Lot 4
(10, 4, 1, 70.00, 400.00, 5200.00, 105.00, '2026-01-01 00:00:00'),
(11, 4, 2, 25.00, 150.00, 1800.00, 40.00, '2026-01-01 00:00:00'),
(12, 4, 3, 110.00, 650.00, 7500.00, 165.00, '2026-01-01 00:00:00');