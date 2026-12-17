USE smart_parking_db;

-- ============================================================================
-- Q1 (CRUD & Filtering): Find all available EV slots in Chennai with hourly rate <= 100
-- ============================================================================
SELECT
    l.name AS lot_name,
    l.city,
    s.slot_code,
    s.floor_level,
    rc.hourly_rate
FROM slot s
INNER JOIN lot l ON s.lot_id = l.id
INNER JOIN slot_type st ON s.slot_type_id = st.id
INNER JOIN rate_card rc ON rc.lot_id = l.id AND rc.slot_type_id = st.id
WHERE l.city = 'Chennai'
  AND st.code = 'EV'
  AND s.status = 'AVAILABLE'
  AND rc.hourly_rate <= 100.00
ORDER BY rc.hourly_rate ASC;

-- ============================================================================
-- Q2 (Overlap Detection): Find slots in Lot 1 that are FREE for '2026-12-14 09:30' to '2026-12-14 11:30'
-- ============================================================================
SELECT
    s.id AS slot_id,
    s.slot_code,
    st.code AS slot_type
FROM slot s
INNER JOIN slot_type st ON s.slot_type_id = st.id
WHERE s.lot_id = 1
  AND s.status <> 'MAINTENANCE'
  AND NOT EXISTS (
      SELECT 1
      FROM booking b
      WHERE b.slot_id = s.id
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        AND b.start_time < '2026-12-14 11:30:00'
        AND b.end_time > '2026-12-14 09:30:00'
  )
ORDER BY s.slot_code;

-- ============================================================================
-- Q3 (LEFT JOIN + IS NULL): Find registered drivers who have NEVER made a booking
-- ============================================================================
SELECT
    u.id AS driver_id,
    u.full_name,
    u.email,
    u.phone
FROM app_user u
LEFT JOIN booking b ON u.id = b.driver_id
WHERE u.role = 'ROLE_DRIVER'
  AND b.id IS NULL;

-- ============================================================================
-- Q4 (RIGHT JOIN): List all parking slots and any bookings assigned to them (including unbooked slots)
-- ============================================================================
SELECT
    s.slot_code,
    l.name AS lot_name,
    b.booking_ref,
    b.status AS booking_status
FROM booking b
RIGHT JOIN slot s ON b.slot_id = s.id
INNER JOIN lot l ON s.lot_id = l.id
ORDER BY l.id, s.slot_code;

-- ============================================================================
-- Q5 (FULL OUTER JOIN Emulation via UNION): Combined audit of all Bookings and Walk-in Gate Sessions
-- ============================================================================
SELECT
    b.booking_ref,
    b.vehicle_plate,
    b.status AS booking_status,
    ee.id AS gate_session_id,
    ee.total_fee
FROM booking b
LEFT JOIN entry_exit ee ON b.id = ee.booking_id
UNION
SELECT
    b.booking_ref,
    ee.vehicle_plate,
    b.status AS booking_status,
    ee.id AS gate_session_id,
    ee.total_fee
FROM booking b
RIGHT JOIN entry_exit ee ON b.id = ee.booking_id;

-- ============================================================================
-- Q6 (Aggregation & HAVING): Lots generating total gate revenue > ₹300.00
-- ============================================================================
SELECT
    l.id AS lot_id,
    l.name AS lot_name,
    l.city,
    COUNT(ee.id) AS completed_sessions,
    SUM(ee.total_fee) AS total_gate_revenue,
    ROUND(AVG(ee.total_fee), 2) AS avg_ticket_size
FROM lot l
INNER JOIN entry_exit ee ON l.id = ee.lot_id
WHERE ee.exit_time IS NOT NULL
GROUP BY l.id, l.name, l.city
HAVING SUM(ee.total_fee) > 300.00
ORDER BY total_gate_revenue DESC;

-- ============================================================================
-- Q7 (Hourly Occupancy Analytics - FR8): Peak entry hours across all lots
-- ============================================================================
SELECT
    HOUR(entry_time) AS entry_hour_utc,
    COUNT(*) AS vehicle_arrivals,
    SUM(CASE WHEN overstay_minutes > 0 THEN 1 ELSE 0 END) AS overstay_count
FROM entry_exit
GROUP BY HOUR(entry_time)
ORDER BY entry_hour_utc ASC;

-- ============================================================================
-- Q8 (Reporting View Query): Query the daily lot revenue summary view
-- ============================================================================
SELECT *
FROM vw_lot_daily_revenue
WHERE total_revenue > 0
ORDER BY operating_date DESC, total_revenue DESC;

-- ============================================================================
-- Q9 (Index Justification): Verify composite index usage (idx_booking_slot_window)
-- ============================================================================
EXPLAIN
SELECT id, booking_ref, start_time, end_time
FROM booking
WHERE slot_id = 1
  AND status IN ('CONFIRMED', 'ACTIVE')
  AND start_time < '2026-12-14 14:00:00'
  AND end_time > '2026-12-14 10:00:00';

-- ============================================================================
-- Q10 (ACID Transaction & Concurrency Control): Atomic Slot Booking with Row Lock
-- ============================================================================
START TRANSACTION;

-- Step 1: Lock the target slot row to prevent concurrent double-booking (NFR-05)
SELECT id, status INTO @slot_id, @slot_status
FROM slot
WHERE id = 2
FOR UPDATE;

-- Step 2: Check for overlapping active/confirmed bookings
SELECT COUNT(*) INTO @overlap_count
FROM booking
WHERE slot_id = 2
  AND status IN ('CONFIRMED', 'ACTIVE')
  AND start_time < '2026-12-14 16:00:00'
  AND end_time > '2026-12-14 14:00:00';

-- Step 3: Insert booking if no overlap exists (demonstrating COMMIT path)
INSERT INTO booking (booking_ref, driver_id, lot_id, slot_id, vehicle_plate, start_time, end_time, estimated_amount, status)
SELECT 'BK-TXN999', 6, 1, 2, 'TN01CD4567', '2026-12-14 14:00:00', '2026-12-14 16:00:00', 120.00, 'CONFIRMED'
WHERE @overlap_count = 0 AND @slot_status <> 'MAINTENANCE';

COMMIT;

-- Rollback Demonstration Example (e.g., if payment authorization fails mid-flight):
START TRANSACTION;
INSERT INTO booking (booking_ref, driver_id, lot_id, slot_id, vehicle_plate, start_time, end_time, estimated_amount, status)
VALUES ('BK-FAIL01', 6, 1, 3, 'TN01CD4567', '2026-12-14 17:00:00', '2026-12-14 19:00:00', 120.00, 'CONFIRMED');
-- Simulated payment gateway failure -> roll back so no orphaned booking remains
ROLLBACK;