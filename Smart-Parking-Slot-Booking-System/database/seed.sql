USE smart_parking_db;

-- 1. Seed Users (1 Admin, 3 Operators, 16 Drivers = 20 Users)
INSERT INTO app_user (id, full_name, email, password_hash, role, phone) VALUES
(1, 'Arjun Admin', 'admin@smartpark.in', '$2a$10$dummyhashadmin000000000000000000000000000000', 'ROLE_ADMIN', '9840010001'),
(2, 'Karthik Operator', 'karthik.op@smartpark.in', '$2a$10$dummyhashop000000000000000000000000000000000', 'ROLE_OPERATOR', '9840010002'),
(3, 'Meera Operator', 'meera.op@smartpark.in', '$2a$10$dummyhashop000000000000000000000000000000000', 'ROLE_OPERATOR', '9840010003'),
(4, 'Suresh Operator', 'suresh.op@smartpark.in', '$2a$10$dummyhashop000000000000000000000000000000000', 'ROLE_OPERATOR', '9840010004'),
(5, 'Vijayaragavan R', 'vijay@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010005'),
(6, 'Priya Nair', 'priya@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010006'),
(7, 'Rahul Sharma', 'rahul@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010007'),
(8, 'Ananya Iyer', 'ananya@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010008'),
(9, 'Vikram Seth', 'vikram@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010009'),
(10, 'Deepa Krishnan', 'deepa@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010010'),
(11, 'Manoj Kumar', 'manoj@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010011'),
(12, 'Sneha Reddy', 'sneha@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010012'),
(13, 'Gokul Raj', 'gokul@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010013'),
(14, 'Divya Menon', 'divya@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010014'),
(15, 'Harish Babu', 'harish@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010015'),
(16, 'Nandini Rao', 'nandini@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010016'),
(17, 'Prakash Verma', 'prakash@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010017'),
(18, 'Kavya Das', 'kavya@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010018'),
(19, 'Rohan Joshi', 'rohan@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010019'),
(20, 'Swathi Pillai', 'swathi@driver.in', '$2a$10$dummyhashdrv00000000000000000000000000000000', 'ROLE_DRIVER', '9840010020');

-- 2. Seed Vehicles (16 Vehicles)
INSERT INTO vehicle (user_id, plate_number, vehicle_category, model) VALUES
(5, 'TN67AB1234', 'CAR', 'Hyundai Creta'),
(5, 'TN67EV9999', 'EV', 'Tata Nexon EV'),
(6, 'TN01CD4567', 'CAR', 'Honda City'),
(7, 'KA05EF8910', 'BIKE', 'Royal Enfield Classic 350'),
(8, 'TN09GH1122', 'EV', 'MG ZS EV'),
(9, 'TN22IJ3344', 'CAR', 'Maruti Swift'),
(10, 'TN10KL5566', 'BIKE', 'Yamaha R15'),
(11, 'TN07MN7788', 'CAR', 'Kia Seltos'),
(12, 'KA01OP9900', 'EV', 'Mahindra XUV400'),
(13, 'TN58QR1212', 'BIKE', 'TVS Apache RTR'),
(14, 'TN37ST3434', 'CAR', 'Toyota Innova'),
(15, 'TN11UV5656', 'CAR', 'Volkswagen Virtus'),
(16, 'TN04WX7878', 'EV', 'BYD Atto 3'),
(17, 'TN18YZ9090', 'BIKE', 'Honda CB350'),
(18, 'TN45AA2323', 'CAR', 'Skoda Slavia'),
(19, 'TN60BB4545', 'CAR', 'Tata Harrier');

-- 3. Seed Slot Types (3 Types)
INSERT INTO slot_type (id, code, description) VALUES
(1, 'CAR', 'Standard Four-Wheeler Parking Bay'),
(2, 'BIKE', 'Two-Wheeler Compact Bay'),
(3, 'EV', 'Electric Vehicle Bay with Fast Charger');

-- 4. Seed Parking Lots (4 Lots across Chennai, Madurai, Bengaluru)
INSERT INTO lot (id, operator_id, name, address, city, total_capacity, is_active) VALUES
(1, 2, 'Tidel Tech Park Plaza', 'OMR Taramani', 'Chennai', 100, TRUE),
(2, 2, 'Anna Nagar Tower Hub', '2nd Avenue', 'Chennai', 60, TRUE),
(3, 3, 'Meenakshi Central Parking', 'West Masi Street', 'Madurai', 80, TRUE),
(4, 4, 'Indiranagar Metro Lot', '100 Feet Road', 'Bengaluru', 50, TRUE);

-- 5. Seed Parking Slots (22 Slots across Lots)
INSERT INTO slot (id, lot_id, slot_type_id, slot_code, floor_level, status) VALUES
(1, 1, 1, 'C-101', 1, 'OCCUPIED'),
(2, 1, 1, 'C-102', 1, 'AVAILABLE'),
(3, 1, 1, 'C-103', 1, 'AVAILABLE'),
(4, 1, 1, 'C-104', 1, 'AVAILABLE'),
(5, 1, 2, 'B-101', 0, 'AVAILABLE'),
(6, 1, 2, 'B-102', 0, 'AVAILABLE'),
(7, 1, 3, 'EV-101', 1, 'OCCUPIED'),
(8, 1, 3, 'EV-102', 1, 'AVAILABLE'),
(9, 2, 1, 'C-201', 1, 'AVAILABLE'),
(10, 2, 1, 'C-202', 1, 'AVAILABLE'),
(11, 2, 2, 'B-201', 0, 'AVAILABLE'),
(12, 2, 3, 'EV-201', 1, 'AVAILABLE'),
(13, 3, 1, 'C-301', 0, 'AVAILABLE'),
(14, 3, 1, 'C-302', 0, 'AVAILABLE'),
(15, 3, 2, 'B-301', 0, 'AVAILABLE'),
(16, 3, 2, 'B-302', 0, 'MAINTENANCE'),
(17, 3, 3, 'EV-301', 0, 'AVAILABLE'),
(18, 4, 1, 'C-401', 1, 'AVAILABLE'),
(19, 4, 1, 'C-402', 1, 'AVAILABLE'),
(20, 4, 2, 'B-401', 0, 'AVAILABLE'),
(21, 4, 3, 'EV-401', 1, 'AVAILABLE'),
(22, 4, 3, 'EV-402', 1, 'AVAILABLE');

-- 6. Seed Rate Cards (12 Rate Cards covering all Lot x SlotType combinations)
INSERT INTO rate_card (lot_id, slot_type_id, hourly_rate, flat_daily_rate, monthly_pass_rate, overstay_hourly_penalty, effective_from) VALUES
(1, 1, 60.00, 350.00, 4500.00, 90.00, '2026-01-01 00:00:00'),
(1, 2, 20.00, 120.00, 1500.00, 30.00, '2026-01-01 00:00:00'),
(1, 3, 95.00, 550.00, 6500.00, 140.00, '2026-01-01 00:00:00'),
(2, 1, 50.00, 300.00, 4000.00, 75.00, '2026-01-01 00:00:00'),
(2, 2, 15.00, 100.00, 1200.00, 25.00, '2026-01-01 00:00:00'),
(2, 3, 85.00, 500.00, 6000.00, 125.00, '2026-01-01 00:00:00'),
(3, 1, 40.00, 250.00, 3000.00, 60.00, '2026-01-01 00:00:00'),
(3, 2, 10.00, 80.00, 900.00, 15.00, '2026-01-01 00:00:00'),
(3, 3, 70.00, 420.00, 5000.00, 105.00, '2026-01-01 00:00:00'),
(4, 1, 70.00, 400.00, 5200.00, 105.00, '2026-01-01 00:00:00'),
(4, 2, 25.00, 150.00, 1800.00, 40.00, '2026-01-01 00:00:00'),
(4, 3, 110.00, 650.00, 7500.00, 165.00, '2026-01-01 00:00:00');

-- 7. Seed Monthly Passes (5 Passes)
INSERT INTO pass (id, driver_id, lot_id, vehicle_plate, slot_type_id, valid_from, valid_until, amount_paid, status) VALUES
(1, 5, 1, 'TN67AB1234', 1, '2026-12-01 00:00:00', '2026-12-31 23:59:59', 4500.00, 'ACTIVE'),
(2, 8, 1, 'TN09GH1122', 3, '2026-12-01 00:00:00', '2026-12-31 23:59:59', 6500.00, 'ACTIVE'),
(3, 13, 3, 'TN58QR1212', 2, '2026-12-01 00:00:00', '2026-12-31 23:59:59', 900.00, 'ACTIVE'),
(4, 7, 4, 'KA05EF8910', 2, '2026-11-01 00:00:00', '2026-11-30 23:59:59', 1800.00, 'EXPIRED'),
(5, 11, 2, 'TN07MN7788', 1, '2026-12-05 00:00:00', '2027-01-04 23:59:59', 4000.00, 'ACTIVE');

-- 8. Seed Bookings (20 Bookings across Lots and Dates)
INSERT INTO booking (id, booking_ref, driver_id, lot_id, slot_id, vehicle_plate, start_time, end_time, estimated_amount, status) VALUES
(1, 'BK-100001', 5, 1, 1, 'TN67AB1234', '2026-12-14 08:00:00', '2026-12-14 12:00:00', 240.00, 'ACTIVE'),
(2, 'BK-100002', 5, 1, 7, 'TN67EV9999', '2026-12-14 09:00:00', '2026-12-14 11:00:00', 190.00, 'ACTIVE'),
(3, 'BK-100003', 6, 1, 2, 'TN01CD4567', '2026-12-13 10:00:00', '2026-12-13 13:00:00', 180.00, 'COMPLETED'),
(4, 'BK-100004', 7, 4, 20, 'KA05EF8910', '2026-12-13 14:00:00', '2026-12-13 17:00:00', 75.00, 'COMPLETED'),
(5, 'BK-100005', 8, 1, 8, 'TN09GH1122', '2026-12-13 09:00:00', '2026-12-13 12:00:00', 285.00, 'COMPLETED'),
(6, 'BK-100006', 9, 2, 9, 'TN22IJ3344', '2026-12-13 11:00:00', '2026-12-13 15:00:00', 200.00, 'COMPLETED'),
(7, 'BK-100007', 10, 2, 11, 'TN10KL5566', '2026-12-13 16:00:00', '2026-12-13 18:00:00', 30.00, 'COMPLETED'),
(8, 'BK-100008', 11, 2, 10, 'TN07MN7788', '2026-12-14 15:00:00', '2026-12-14 18:00:00', 150.00, 'CONFIRMED'),
(9, 'BK-100009', 12, 4, 21, 'KA01OP9900', '2026-12-14 10:00:00', '2026-12-14 13:00:00', 330.00, 'COMPLETED'),
(10, 'BK-100010', 13, 3, 15, 'TN58QR1212', '2026-12-12 09:00:00', '2026-12-12 12:00:00', 30.00, 'COMPLETED'),
(11, 'BK-100011', 14, 3, 13, 'TN37ST3434', '2026-12-12 10:00:00', '2026-12-12 14:00:00', 160.00, 'COMPLETED'),
(12, 'BK-100012', 15, 1, 3, 'TN11UV5656', '2026-12-12 13:00:00', '2026-12-12 16:00:00', 180.00, 'COMPLETED'),
(13, 'BK-100013', 16, 1, 8, 'TN04WX7878', '2026-12-15 09:00:00', '2026-12-15 12:00:00', 285.00, 'CONFIRMED'),
(14, 'BK-100014', 17, 1, 5, 'TN18YZ9090', '2026-12-15 10:00:00', '2026-12-15 14:00:00', 80.00, 'CONFIRMED'),
(15, 'BK-100015', 18, 3, 14, 'TN45AA2323', '2026-12-15 11:00:00', '2026-12-15 15:00:00', 160.00, 'CANCELLED'),
(16, 'BK-100016', 19, 4, 18, 'TN60BB4545', '2026-12-11 08:00:00', '2026-12-11 12:00:00', 280.00, 'COMPLETED'),
(17, 'BK-100017', 6, 1, 4, 'TN01CD4567', '2026-12-11 14:00:00', '2026-12-11 17:00:00', 180.00, 'COMPLETED'),
(18, 'BK-100018', 9, 2, 9, 'TN22IJ3344', '2026-12-10 09:00:00', '2026-12-10 11:00:00', 100.00, 'NO_SHOW'),
(19, 'BK-100019', 12, 4, 22, 'KA01OP9900', '2026-12-16 09:00:00', '2026-12-16 12:00:00', 330.00, 'CONFIRMED'),
(20, 'BK-100020', 5, 3, 17, 'TN67EV9999', '2026-12-16 14:00:00', '2026-12-16 17:00:00', 210.00, 'CONFIRMED');

-- 9. Seed Entry/Exit Records (14 Completed/Active Gate Logs)
INSERT INTO entry_exit (id, booking_id, lot_id, slot_id, vehicle_plate, entry_time, exit_time, overstay_minutes, total_fee, recorded_by_operator_id) VALUES
(1, 1, 1, 1, 'TN67AB1234', '2026-12-14 08:05:00', NULL, 0, NULL, 2),
(2, 2, 1, 7, 'TN67EV9999', '2026-12-14 09:02:00', NULL, 0, NULL, 2),
(3, 3, 1, 2, 'TN01CD4567', '2026-12-13 10:00:00', '2026-12-13 12:55:00', 0, 180.00, 2),
(4, 4, 4, 20, 'KA05EF8910', '2026-12-13 14:05:00', '2026-12-13 18:10:00', 70, 155.00, 4),
(5, 5, 1, 8, 'TN09GH1122', '2026-12-13 09:00:00', '2026-12-13 12:00:00', 0, 285.00, 2),
(6, 6, 2, 9, 'TN22IJ3344', '2026-12-13 11:10:00', '2026-12-13 15:00:00', 0, 200.00, 2),
(7, 7, 2, 11, 'TN10KL5566', '2026-12-13 16:00:00', '2026-12-13 19:00:00', 60, 55.00, 2),
(8, 9, 4, 21, 'KA01OP9900', '2026-12-14 10:00:00', '2026-12-14 13:05:00', 5, 330.00, 4),
(9, 10, 3, 15, 'TN58QR1212', '2026-12-12 09:00:00', '2026-12-12 12:00:00', 0, 30.00, 3),
(10, 11, 3, 13, 'TN37ST3434', '2026-12-12 10:15:00', '2026-12-12 15:20:00', 80, 280.00, 3),
(11, 12, 1, 3, 'TN11UV5656', '2026-12-12 13:00:00', '2026-12-12 16:00:00', 0, 180.00, 2),
(12, 16, 4, 18, 'TN60BB4545', '2026-12-11 08:00:00', '2026-12-11 12:00:00', 0, 280.00, 4),
(13, 17, 1, 4, 'TN01CD4567', '2026-12-11 14:00:00', '2026-12-11 17:00:00', 0, 180.00, 2),
(14, NULL, 1, 6, 'TN09ZZ9999', '2026-12-13 11:00:00', '2026-12-13 13:00:00', 0, 40.00, 2);

-- 10. Seed Payments (14 Completed Payments)
INSERT INTO payment (transaction_ref, booking_id, pass_id, entry_exit_id, amount, payment_method, payment_status, paid_at) VALUES
('TXN-PASS-001', NULL, 1, NULL, 4500.00, 'UPI', 'SUCCESS', '2026-12-01 08:00:00'),
('TXN-PASS-002', NULL, 2, NULL, 6500.00, 'CARD', 'SUCCESS', '2026-12-01 09:30:00'),
('TXN-PASS-003', NULL, 3, NULL, 900.00, 'UPI', 'SUCCESS', '2026-12-01 10:15:00'),
('TXN-GATE-003', 3, NULL, 3, 180.00, 'UPI', 'SUCCESS', '2026-12-13 12:56:00'),
('TXN-GATE-004', 4, NULL, 4, 155.00, 'CARD', 'SUCCESS', '2026-12-13 18:12:00'),
('TXN-GATE-005', 5, NULL, 5, 285.00, 'WALLET', 'SUCCESS', '2026-12-13 12:01:00'),
('TXN-GATE-006', 6, NULL, 6, 200.00, 'UPI', 'SUCCESS', '2026-12-13 15:02:00'),
('TXN-GATE-007', 7, NULL, 7, 55.00, 'CASH', 'SUCCESS', '2026-12-13 19:01:00'),
('TXN-GATE-008', 9, NULL, 8, 330.00, 'UPI', 'SUCCESS', '2026-12-14 13:06:00'),
('TXN-GATE-009', 10, NULL, 9, 30.00, 'UPI', 'SUCCESS', '2026-12-12 12:01:00'),
('TXN-GATE-010', 11, NULL, 10, 280.00, 'CARD', 'SUCCESS', '2026-12-12 15:22:00'),
('TXN-GATE-011', 12, NULL, 11, 180.00, 'UPI', 'SUCCESS', '2026-12-12 16:02:00'),
('TXN-GATE-012', 16, NULL, 12, 280.00, 'WALLET', 'SUCCESS', '2026-12-11 12:03:00'),
('TXN-GATE-014', NULL, NULL, 14, 40.00, 'CASH', 'SUCCESS', '2026-12-13 13:01:00');