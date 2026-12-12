-- ============================================================================
-- Assessment 2 (Day 24) - 10 Business Questions, View, EXPLAIN & Transactions
-- ============================================================================

USE hcl_a2_parking_db;

-- ----------------------------------------------------------------------------
-- Q1 (CRUD & Filtering): Find active EV_CHARGING or SUV slots in Chennai or
-- Bengaluru ordered by zone_id and slot_number (WHERE, IN, ORDER BY, LIMIT)
-- ----------------------------------------------------------------------------
SELECT s.slot_id,
       z.zone_code,
       z.city,
       s.slot_number,
       s.slot_type,
       s.status
FROM parking_slots s
INNER JOIN parking_zones z ON s.zone_id = z.zone_id
WHERE z.city IN ('Chennai', 'Bengaluru')
  AND s.slot_type IN ('EV_CHARGING', 'SUV')
  AND s.status = 'AVAILABLE'
ORDER BY z.zone_id ASC, s.slot_number ASC
LIMIT 10;

-- ----------------------------------------------------------------------------
-- Q2 (CRUD & Filtering): Find COMPLETED bookings between Dec 1 and Dec 7, 2026
-- for Tamil Nadu vehicles ('TN%') with amount BETWEEN 150 and 450
-- ----------------------------------------------------------------------------
SELECT b.booking_id,
       b.vehicle_plate,
       b.start_time,
       b.end_time,
       b.total_amount
FROM bookings b
WHERE b.booking_status = 'COMPLETED'
  AND b.vehicle_plate LIKE 'TN%'
  AND b.start_time BETWEEN '2026-12-01 00:00:00' AND '2026-12-07 23:59:59'
  AND b.total_amount BETWEEN 150.00 AND 450.00
ORDER BY b.total_amount DESC;

-- ----------------------------------------------------------------------------
-- Q3 (LEFT JOIN Anti-Join): List registered drivers who have NEVER made a booking
-- ----------------------------------------------------------------------------
SELECT u.user_id,
       u.full_name,
       u.email,
       u.created_at
FROM app_users u
LEFT JOIN bookings b ON u.user_id = b.user_id
WHERE u.user_role = 'DRIVER'
  AND b.booking_id IS NULL
ORDER BY u.user_id ASC;

-- ----------------------------------------------------------------------------
-- Q4 (INNER JOIN + GROUP BY + SUM/COUNT): Total completed bookings and collected
-- revenue per city
-- ----------------------------------------------------------------------------
SELECT z.city,
       COUNT(DISTINCT b.booking_id) AS completed_bookings,
       SUM(p.paid_amount) AS total_revenue,
       ROUND(AVG(p.paid_amount), 2) AS avg_payment
FROM parking_zones z
INNER JOIN parking_slots s ON z.zone_id = s.zone_id
INNER JOIN bookings b ON s.slot_id = b.slot_id
INNER JOIN payments p ON b.booking_id = p.booking_id
WHERE b.booking_status = 'COMPLETED'
  AND p.payment_status = 'SUCCESS'
GROUP BY z.city
ORDER BY total_revenue DESC;

-- ----------------------------------------------------------------------------
-- Q5 (GROUP BY + HAVING): Frequent drivers with more than 2 completed bookings
-- and total spend exceeding Rs. 600
-- ----------------------------------------------------------------------------
SELECT u.user_id,
       u.full_name,
       COUNT(b.booking_id) AS completed_trips,
       SUM(b.total_amount) AS total_spent
FROM app_users u
INNER JOIN bookings b ON u.user_id = b.user_id
WHERE b.booking_status = 'COMPLETED'
GROUP BY u.user_id, u.full_name
HAVING COUNT(b.booking_id) > 2
   AND SUM(b.total_amount) > 600.00
ORDER BY total_spent DESC;

-- ----------------------------------------------------------------------------
-- Q6 (RIGHT JOIN): Show all parking slots (including unbooked slots) and their
-- count of completed bookings
-- ----------------------------------------------------------------------------
SELECT s.slot_id,
       z.zone_code,
       s.slot_number,
       s.slot_type,
       COUNT(b.booking_id) AS completed_booking_count
FROM bookings b
RIGHT JOIN parking_slots s
        ON b.slot_id = s.slot_id
       AND b.booking_status = 'COMPLETED'
INNER JOIN parking_zones z ON s.zone_id = z.zone_id
GROUP BY s.slot_id, z.zone_code, s.slot_number, s.slot_type
ORDER BY completed_booking_count DESC, s.slot_id ASC;

-- ----------------------------------------------------------------------------
-- Q7 (Emulated FULL OUTER JOIN via UNION): Full reconciliation of all bookings
-- and all payment records (including confirmed bookings awaiting payment)
-- ----------------------------------------------------------------------------
SELECT b.booking_id,
       b.booking_status,
       b.total_amount AS billed_amount,
       p.payment_id,
       p.payment_status,
       p.paid_amount
FROM bookings b
LEFT JOIN payments p ON b.booking_id = p.booking_id
UNION
SELECT b.booking_id,
       b.booking_status,
       b.total_amount AS billed_amount,
       p.payment_id,
       p.payment_status,
       p.paid_amount
FROM bookings b
RIGHT JOIN payments p ON b.booking_id = p.booking_id
ORDER BY booking_id ASC, payment_id ASC;

-- ----------------------------------------------------------------------------
-- Q8 (Aggregation by Payment Mode): Success rate and total volume by payment_mode
-- ----------------------------------------------------------------------------
SELECT payment_mode,
       COUNT(*) AS total_attempts,
       SUM(CASE WHEN payment_status = 'SUCCESS' THEN 1 ELSE 0 END) AS successful_txns,
       SUM(CASE WHEN payment_status = 'SUCCESS' THEN paid_amount ELSE 0.00 END) AS net_settled_amount
FROM payments
GROUP BY payment_mode
ORDER BY net_settled_amount DESC;

-- ----------------------------------------------------------------------------
-- Q9 (Reporting View Query): Query vw_zone_revenue_report for zones > Rs. 500
-- ----------------------------------------------------------------------------
SELECT zone_code,
       zone_name,
       city,
       completed_bookings,
       collected_revenue,
       avg_ticket_value
FROM vw_zone_revenue_report
WHERE collected_revenue > 500.00
ORDER BY collected_revenue DESC;

-- ----------------------------------------------------------------------------
-- Q10 (Index Verification with EXPLAIN): Demonstrate composite index usage on
-- bookings(user_id, booking_status, start_time)
-- ----------------------------------------------------------------------------
EXPLAIN
SELECT booking_id, slot_id, start_time, total_amount
FROM bookings
WHERE user_id = 1
  AND booking_status = 'COMPLETED'
  AND start_time >= '2026-12-01 00:00:00';


-- ============================================================================
-- Multi-Table Transaction Demo: COMMIT & Forced-Failure ROLLBACK (Criterion 7)
-- ============================================================================

-- Demo A: Atomic Checkout & Payment Completion (COMMIT)
START TRANSACTION;

SELECT status FROM parking_slots WHERE slot_id = 3 FOR UPDATE;

UPDATE bookings
SET booking_status = 'COMPLETED'
WHERE booking_id = 122;

UPDATE parking_slots
SET status = 'AVAILABLE'
WHERE slot_id = 3;

INSERT INTO payments (payment_id, booking_id, paid_amount, payment_mode, payment_status)
VALUES (521, 122, 180.00, 'UPI', 'SUCCESS');

COMMIT;

-- Demo B: Forced Failure Mid-Checkout (negative payment fails CHECK) -> ROLLBACK
START TRANSACTION;

UPDATE bookings
SET booking_status = 'COMPLETED'
WHERE booking_id = 123;

UPDATE parking_slots
SET status = 'AVAILABLE'
WHERE slot_id = 7;

-- Fails CHECK (paid_amount > 0) -> Error 3819; ROLLBACK restores booking 123 & slot 7
INSERT INTO payments (payment_id, booking_id, paid_amount, payment_mode, payment_status)
VALUES (522, 123, -320.00, 'CARD', 'SUCCESS');

ROLLBACK;

-- Verify booking 123 is still CONFIRMED and slot 7 is still OCCUPIED
SELECT booking_id, booking_status FROM bookings WHERE booking_id IN (122, 123);
SELECT slot_id, status FROM parking_slots WHERE slot_id IN (3, 7);