-- ============================================================================
-- Assessment 2 (Day 24) - Seed Data (seed.sql) -> >= 20 Rows per Main Table
-- ============================================================================

USE hcl_a2_parking_db;

-- 1. 20 Users (Users 18, 19, 20 intentionally have 0 bookings for LEFT JOIN anti-joins)
INSERT INTO app_users (user_id, full_name, email, phone, user_role) VALUES
(1,  'Aarav Subramanian',  'aarav@mail.com',    '9840010001', 'DRIVER'),
(2,  'Ananya Krishnan',    'ananya@mail.com',   '9840010002', 'DRIVER'),
(3,  'Bhavya Natarajan',   'bhavya@mail.com',   '9840010003', 'DRIVER'),
(4,  'Charan Velmurugan',  'charan@mail.com',   NULL,         'DRIVER'),
(5,  'Divya Bharathi',     'divya@mail.com',    '9840010005', 'DRIVER'),
(6,  'Eshan Menon',        'eshan@mail.com',    '9840010006', 'DRIVER'),
(7,  'Farah Siddiqui',     'farah@mail.com',    '9840010007', 'DRIVER'),
(8,  'Gokul Ramesh',       'gokul@mail.com',    NULL,         'DRIVER'),
(9,  'Harini Sundaram',    'harini@mail.com',   '9840010009', 'DRIVER'),
(10, 'Karthik Narayanan',  'karthik@mail.com',  '9840010010', 'DRIVER'),
(11, 'Lavanya Murugan',    'lavanya@mail.com',  '9840010011', 'DRIVER'),
(12, 'Manoj Selvam',       'manoj@mail.com',    '9840010012', 'DRIVER'),
(13, 'Nandini Rajesh',     'nandini@mail.com',  '9840010013', 'DRIVER'),
(14, 'Pranav Gopal',       'pranav@mail.com',   NULL,         'DRIVER'),
(15, 'Raghav Iyer',        'raghav@mail.com',   '9840010015', 'DRIVER'),
(16, 'Sanjay Prakash',     'sanjay@mail.com',   '9840010016', 'OPERATOR'),
(17, 'Swathi Anand',       'swathi@mail.com',   '9840010017', 'OPERATOR'),
(18, 'Vikram Sethuraman',  'vikram@mail.com',   '9840010018', 'DRIVER'),
(19, 'Keerthana Mohan',    'keerthana@mail.com','9840010019', 'DRIVER'),
(20, 'Meenakshi Devi',     'meenakshi@mail.com','9840010020', 'ADMIN');

-- 2. 6 Parking Zones
INSERT INTO parking_zones (zone_id, zone_code, zone_name, city, hourly_rate, is_active) VALUES
(1, 'CHN-TNR', 'T-Nagar Central Plaza',   'Chennai',   60.00, TRUE),
(2, 'CHN-OMR', 'OMR Tech Corridor Hub',   'Chennai',   80.00, TRUE),
(3, 'BLR-IND', 'Indiranagar Metro Deck',  'Bengaluru', 100.00, TRUE),
(4, 'BLR-WFD', 'Whitefield IT Park Lot',  'Bengaluru', 90.00, TRUE),
(5, 'HYD-HTC', 'HITEC City Tower Lot',    'Hyderabad', 75.00, TRUE),
(6, 'MUM-BKC', 'BKC Executive Basement',  'Mumbai',    150.00, FALSE);

-- 3. 24 Parking Slots (Slots 21–24 intentionally never booked)
INSERT INTO parking_slots (slot_id, zone_id, slot_number, slot_type, status) VALUES
(1,  1, 'A-01', 'COMPACT',     'AVAILABLE'),
(2,  1, 'A-02', 'SUV',         'AVAILABLE'),
(3,  1, 'A-03', 'EV_CHARGING', 'OCCUPIED'),
(4,  1, 'A-04', 'COMPACT',     'AVAILABLE'),
(5,  2, 'B-01', 'COMPACT',     'AVAILABLE'),
(6,  2, 'B-02', 'EV_CHARGING', 'AVAILABLE'),
(7,  2, 'B-03', 'SUV',         'OCCUPIED'),
(8,  2, 'B-04', 'COMPACT',     'MAINTENANCE'),
(9,  3, 'C-01', 'COMPACT',     'AVAILABLE'),
(10, 3, 'C-02', 'SUV',         'AVAILABLE'),
(11, 3, 'C-03', 'EV_CHARGING', 'OCCUPIED'),
(12, 3, 'C-04', 'SUV',         'AVAILABLE'),
(13, 4, 'D-01', 'COMPACT',     'AVAILABLE'),
(14, 4, 'D-02', 'EV_CHARGING', 'AVAILABLE'),
(15, 4, 'D-03', 'SUV',         'AVAILABLE'),
(16, 4, 'D-04', 'COMPACT',     'AVAILABLE'),
(17, 5, 'E-01', 'COMPACT',     'AVAILABLE'),
(18, 5, 'E-02', 'SUV',         'AVAILABLE'),
(19, 5, 'E-03', 'EV_CHARGING', 'AVAILABLE'),
(20, 5, 'E-04', 'COMPACT',     'AVAILABLE'),
(21, 6, 'F-01', 'SUV',         'AVAILABLE'),
(22, 6, 'F-02', 'EV_CHARGING', 'AVAILABLE'),
(23, 6, 'F-03', 'COMPACT',     'MAINTENANCE'),
(24, 1, 'A-05', 'EV_CHARGING', 'AVAILABLE');

-- 4. 24 Bookings
INSERT INTO bookings (booking_id, user_id, slot_id, vehicle_plate, start_time, end_time, total_amount, booking_status) VALUES
(101, 1,  1,  'TN01AB1234', '2026-12-01 09:00:00', '2026-12-01 12:00:00', 180.00, 'COMPLETED'),
(102, 1,  5,  'TN01AB1234', '2026-12-02 10:00:00', '2026-12-02 14:00:00', 320.00, 'COMPLETED'),
(103, 2,  2,  'TN09CD5678', '2026-12-02 11:00:00', '2026-12-02 13:00:00', 120.00, 'COMPLETED'),
(104, 2,  6,  'TN09CD5678', '2026-12-03 08:00:00', '2026-12-03 13:00:00', 400.00, 'COMPLETED'),
(105, 3,  9,  'KA01EF1111', '2026-12-03 09:30:00', '2026-12-03 12:30:00', 300.00, 'COMPLETED'),
(106, 3,  10, 'KA01EF1111', '2026-12-04 14:00:00', '2026-12-04 18:00:00', 400.00, 'COMPLETED'),
(107, 4,  13, 'KA05GH2222', '2026-12-04 10:00:00', '2026-12-04 12:00:00', 180.00, 'COMPLETED'),
(108, 5,  4,  'TN07IJ3333', '2026-12-05 09:00:00', '2026-12-05 11:00:00', 120.00, 'CANCELLED'),
(109, 6,  14, 'KA03KL4444', '2026-12-05 15:00:00', '2026-12-05 19:00:00', 360.00, 'COMPLETED'),
(110, 7,  17, 'TS09MN5555', '2026-12-06 10:00:00', '2026-12-06 14:00:00', 300.00, 'COMPLETED'),
(111, 8,  18, 'TS08OP6666', '2026-12-06 12:00:00', '2026-12-06 15:00:00', 225.00, 'COMPLETED'),
(112, 9,  12, 'KA02QR7777', '2026-12-07 09:00:00', '2026-12-07 14:00:00', 500.00, 'COMPLETED'),
(113, 10, 15, 'KA04ST8888', '2026-12-07 11:00:00', '2026-12-07 13:00:00', 180.00, 'COMPLETED'),
(114, 11, 19, 'TS07UV9999', '2026-12-08 08:30:00', '2026-12-08 12:30:00', 300.00, 'COMPLETED'),
(115, 12, 16, 'KA51WX1010', '2026-12-08 14:00:00', '2026-12-08 17:00:00', 270.00, 'COMPLETED'),
(116, 13, 20, 'TS10YZ2020', '2026-12-09 10:00:00', '2026-12-09 12:00:00', 150.00, 'CANCELLED'),
(117, 14, 1,  'TN10AA3030', '2026-12-09 15:00:00', '2026-12-09 18:00:00', 180.00, 'COMPLETED'),
(118, 15, 5,  'TN22BB4040', '2026-12-10 09:00:00', '2026-12-10 13:00:00', 320.00, 'COMPLETED'),
(119, 1,  9,  'TN01AB1234', '2026-12-10 14:00:00', '2026-12-10 17:00:00', 300.00, 'COMPLETED'),
(120, 3,  12, 'KA01EF1111', '2026-12-11 10:00:00', '2026-12-11 15:00:00', 500.00, 'COMPLETED'),
(121, 5,  2,  'TN07IJ3333', '2026-12-11 16:00:00', '2026-12-11 19:00:00', 180.00, 'COMPLETED'),
(122, 1,  3,  'TN01AB1234', '2026-12-12 08:00:00', '2026-12-12 11:00:00', 180.00, 'CONFIRMED'),
(123, 2,  7,  'TN09CD5678', '2026-12-12 08:30:00', '2026-12-12 12:30:00', 320.00, 'CONFIRMED'),
(124, 3,  11, 'KA01EF1111', '2026-12-12 09:00:00', '2026-12-12 12:00:00', 300.00, 'CONFIRMED');

-- 5. 20 Payments (Includes FAILED & REFUNDED records to test filtering)
INSERT INTO payments (payment_id, booking_id, paid_amount, payment_mode, payment_status, paid_at) VALUES
(501, 101, 180.00, 'UPI',    'SUCCESS',  '2026-12-01 12:02:00'),
(502, 102, 320.00, 'CARD',   'SUCCESS',  '2026-12-02 14:05:00'),
(503, 103, 120.00, 'UPI',    'SUCCESS',  '2026-12-02 13:01:00'),
(504, 104, 400.00, 'WALLET', 'SUCCESS',  '2026-12-03 13:03:00'),
(505, 105, 300.00, 'CARD',   'SUCCESS',  '2026-12-03 12:35:00'),
(506, 106, 400.00, 'UPI',    'SUCCESS',  '2026-12-04 18:02:00'),
(507, 107, 180.00, 'UPI',    'SUCCESS',  '2026-12-04 12:01:00'),
(508, 108, 120.00, 'CARD',   'REFUNDED', '2026-12-05 08:45:00'),
(509, 109, 360.00, 'UPI',    'SUCCESS',  '2026-12-05 19:04:00'),
(510, 110, 300.00, 'WALLET', 'SUCCESS',  '2026-12-06 14:02:00'),
(511, 111, 225.00, 'UPI',    'SUCCESS',  '2026-12-06 15:01:00'),
(512, 112, 500.00, 'CARD',   'SUCCESS',  '2026-12-07 14:06:00'),
(513, 113, 180.00, 'UPI',    'FAILED',   '2026-12-07 13:01:00'),
(514, 113, 180.00, 'CARD',   'SUCCESS',  '2026-12-07 13:04:00'),
(515, 114, 300.00, 'UPI',    'SUCCESS',  '2026-12-08 12:32:00'),
(516, 115, 270.00, 'WALLET', 'SUCCESS',  '2026-12-08 17:02:00'),
(517, 117, 180.00, 'UPI',    'SUCCESS',  '2026-12-09 18:03:00'),
(518, 118, 320.00, 'CARD',   'SUCCESS',  '2026-12-10 13:01:00'),
(519, 119, 300.00, 'UPI',    'SUCCESS',  '2026-12-10 17:02:00'),
(520, 120, 500.00, 'CARD',   'SUCCESS',  '2026-12-11 15:05:00');