-- 1. Demonstrate ROLLBACK (undoing an accidental or invalid update)
START TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, marks, enrolled_on)
VALUES (15, 107, 205, 88.00, '2026-08-10');

-- Verify uncommitted row exists within the active session
SELECT * FROM Enrollment WHERE enrollment_id = 15;

-- Roll back the transaction; row 15 is discarded
ROLLBACK;

-- Confirm row 15 was not persisted
SELECT * FROM Enrollment WHERE enrollment_id = 15;


-- 2. Demonstrate COMMIT (persisting a valid enrollment update)
START TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, marks, enrolled_on)
VALUES (15, 108, 205, 91.50, '2026-08-10');

-- Permanently save the transaction
COMMIT;

-- Confirm row 15 is permanently stored
SELECT * FROM Enrollment WHERE enrollment_id = 15;