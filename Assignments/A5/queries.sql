-- 1. SELECT queries using WHERE, IN, BETWEEN, and LIKE
-- 1a. WHERE + IN: Students in IT or CSE departments
SELECT student_id, full_name, department
FROM Student
WHERE department IN ('IT', 'CSE');

-- 1b. BETWEEN: Enrollments with marks between 75.00 and 95.00
SELECT enrollment_id, student_id, course_id, marks
FROM Enrollment
WHERE marks BETWEEN 75.00 AND 95.00
ORDER BY marks DESC;

-- 1c. LIKE: Students whose full name starts with 'A' or 'K'
SELECT student_id, full_name, email
FROM Student
WHERE full_name LIKE 'A%' OR full_name LIKE 'K%';

-- 2. INNER JOIN and LEFT JOIN queries
-- 2a. INNER JOIN: Only students who are actively enrolled in courses
SELECT s.student_id, s.full_name, c.course_code, c.course_name, e.marks
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_code;

-- 2b. LEFT JOIN: Display ALL courses, including courses with zero enrollments (e.g., CS305)
SELECT c.course_code, c.course_name, s.full_name AS enrolled_student, e.marks
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
LEFT JOIN Student s    ON e.student_id = s.student_id
ORDER BY c.course_code;

-- 3. GROUP BY, HAVING, COUNT, and AVG: Course-wise performance report
-- Shows courses with at least 2 enrolled students and calculates headcount & average marks
SELECT 
    c.course_code,
    c.course_name,
    COUNT(e.student_id) AS total_enrolled,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_code, c.course_name
HAVING COUNT(e.student_id) >= 2
ORDER BY average_marks DESC;