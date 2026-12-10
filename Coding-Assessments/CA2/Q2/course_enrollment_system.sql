-- ============================================================================
-- 1. DATABASE & TABLE CREATION WITH CONSTRAINTS
-- ============================================================================
CREATE DATABASE IF NOT EXISTS course_enrollment_db;
USE course_enrollment_db;

DROP VIEW IF EXISTS vw_student_enrollment_summary;
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'COMPLETED', 'DROPPED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES Student(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES Course(course_id) ON DELETE RESTRICT,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id)
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id) ON DELETE CASCADE
);

-- ============================================================================
-- 2. DATA INSERTION (10+ Students, 5+ Courses, 15+ Enrollments, Payments)
-- ============================================================================
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
(1, 'Arjun Kumar', 'Computer Science', 'arjun.k@univ.edu', '2025-07-15'),
(2, 'Priya Sharma', 'Information Tech', 'priya.s@univ.edu', '2025-07-16'),
(3, 'Rahul Verma', 'Electronics', 'rahul.v@univ.edu', '2025-07-18'),
(4, 'Sneha Reddy', 'Computer Science', 'sneha.r@univ.edu', '2025-07-19'),
(5, 'Vikram Singh', 'Mechanical', 'vikram.s@univ.edu', '2025-07-20'),
(6, 'Ananya Nair', 'Information Tech', 'ananya.n@univ.edu', '2025-07-21'),
(7, 'Karthik Raja', 'Computer Science', 'karthik.r@univ.edu', '2025-07-22'),
(8, 'Divya Menon', 'Electronics', 'divya.m@univ.edu', '2025-07-23'),
(9, 'Rohan Das', 'Mechanical', 'rohan.d@univ.edu', '2025-07-24'),
(10, 'Meera Iyer', 'Computer Science', 'meera.i@univ.edu', '2025-07-25'),
(11, 'Siddharth Nair', 'Information Tech', 'siddharth.n@univ.edu', '2025-07-26'); -- Unenrolled student for LEFT JOIN test

INSERT INTO Course (course_id, course_name, category, course_fee) VALUES
(101, 'Full-Stack Spring Boot & React', 'Software Engineering', 15000.00),
(102, 'Data Structures & Algorithms in C++', 'Core CS', 8500.00),
(103, 'Cloud Computing & Docker Mastery', 'DevOps', 18000.00),
(104, 'Machine Learning Foundations', 'Data Science', 25000.00),
(105, 'SQL & Relational Database Design', 'Database', 4500.00);

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(1001, 1, 101, '2026-01-10', 'ACTIVE'),
(1002, 1, 102, '2026-01-12', 'COMPLETED'),
(1003, 2, 101, '2026-01-14', 'ACTIVE'),
(1004, 2, 103, '2026-01-15', 'ACTIVE'),
(1005, 3, 102, '2026-01-16', 'ACTIVE'),
(1006, 4, 101, '2026-01-18', 'ACTIVE'),
(1007, 4, 104, '2026-01-20', 'ACTIVE'),
(1008, 5, 105, '2026-01-22', 'COMPLETED'),
(1009, 6, 101, '2026-01-25', 'ACTIVE'),
(1010, 6, 102, '2026-01-26', 'ACTIVE'),
(1011, 7, 103, '2026-01-28', 'ACTIVE'),
(1012, 8, 102, '2026-02-01', 'ACTIVE'),
(1013, 9, 105, '2026-02-03', 'DROPPED'),
(1014, 10, 101, '2026-02-05', 'ACTIVE'),
(1015, 10, 103, '2026-02-06', 'ACTIVE');

INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(5001, 1001, 15000.00, '2026-01-10', 'SUCCESS'),
(5002, 1002, 8500.00, '2026-01-12', 'SUCCESS'),
(5003, 1003, 15000.00, '2026-01-14', 'SUCCESS'),
(5004, 1004, 18000.00, '2026-01-15', 'PENDING'),
(5005, 1005, 8500.00, '2026-01-16', 'SUCCESS'),
(5006, 1006, 15000.00, '2026-01-18', 'SUCCESS'),
(5007, 1007, 25000.00, '2026-01-20', 'FAILED'),
(5008, 1008, 4500.00, '2026-01-22', 'SUCCESS'),
(5009, 1009, 15000.00, '2026-01-25', 'SUCCESS'),
(5010, 1010, 8500.00, '2026-01-26', 'SUCCESS'),
(5011, 1011, 18000.00, '2026-01-28', 'PENDING'),
(5012, 1012, 8500.00, '2026-02-01', 'SUCCESS'),
(5013, 1014, 15000.00, '2026-02-05', 'SUCCESS');
-- Note: Enrollments 1013 and 1015 have no payment rows yet

-- ============================================================================
-- 3. ANALYTICAL & OPERATIONAL QUERIES
-- ============================================================================

-- Task 3: Retrieve students belonging to a particular department using WHERE
SELECT student_id, student_name, email, admission_date
FROM Student
WHERE department = 'Computer Science';

-- Task 4: Display courses with fees between ₹5,000 and ₹20,000 using BETWEEN
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00;

-- Task 5: Retrieve students enrolled in multiple courses using INNER JOIN
SELECT s.student_id, s.student_name, s.department, COUNT(e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.course_id) > 1;

-- Task 6: Display all students, including those who have not enrolled in any course, using LEFT JOIN
SELECT s.student_id, s.student_name, s.department, e.enrollment_id, c.course_name, e.status
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_id;

-- Task 7: Generate a course-wise enrollment report using GROUP BY and COUNT()
SELECT c.course_id, c.course_name, c.category, COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
ORDER BY total_enrollments DESC;

-- Task 8: Display courses having more than three enrollments using HAVING
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- Task 9: Calculate the total revenue collected from successful payments using SUM()
SELECT SUM(amount) AS total_collected_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- Task 10: Create a VIEW to display student name, course name, enrollment date, and payment status
CREATE VIEW vw_student_enrollment_summary AS
SELECT 
    s.student_name,
    c.course_name,
    e.enrollment_date,
    COALESCE(p.payment_status, 'NOT INITIATED') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id;

-- Verify the View
SELECT * FROM vw_student_enrollment_summary;

-- Task 11: Create an INDEX to improve student enrollment search performance
CREATE INDEX idx_enrollment_student_course ON Enrollment(student_id, course_id);

-- Task 12: Demonstrate a transaction using COMMIT and ROLLBACK
-- Example A: Successful Transaction with COMMIT
START TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1016, 11, 102, '2026-02-10', 'ACTIVE');

INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5014, 1016, 8500.00, '2026-02-10', 'SUCCESS');
COMMIT;

-- Example B: Failed/Cancelled Transaction with ROLLBACK
START TRANSACTION;
UPDATE Payment SET payment_status = 'FAILED' WHERE payment_id = 5014;
-- Simulating an error or validation check failure, reverting the update
ROLLBACK;

-- Task 13: Identify students who have enrolled but not completed payment
SELECT DISTINCT 
    s.student_id,
    s.student_name,
    s.email,
    c.course_name,
    e.enrollment_id,
    COALESCE(p.payment_status, 'NO PAYMENT RECORD') AS current_payment_status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IS NULL OR p.payment_status <> 'SUCCESS';