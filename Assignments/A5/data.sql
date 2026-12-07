INSERT INTO Student (student_id, full_name, email, department, enrollment_year) VALUES
(101, 'Aarav Sharma',    'aarav.sharma@college.edu',    'IT',  2023),
(102, 'Diya Nair',       'diya.nair@college.edu',       'CSE', 2023),
(103, 'Karthik Raja',    'karthik.raja@college.edu',    'IT',  2023),
(104, 'Meera Iyer',      'meera.iyer@college.edu',      'ECE', 2024),
(105, 'Rohan Verma',     'rohan.verma@college.edu',     'CSE', 2022),
(106, 'Sneha Pillai',    'sneha.pillai@college.edu',    'IT',  2024),
(107, 'Vikram Das',      'vikram.das@college.edu',      'EEE', 2023),
(108, 'Ananya Menon',    'ananya.menon@college.edu',    'CSE', 2024),
(109, 'Pranav Kulkarni', 'pranav.kulkarni@college.edu', 'ECE', 2022),
(110, 'Kavya Krishnan',  'kavya.krishnan@college.edu',  'IT',  2023);

INSERT INTO Course (course_id, course_code, course_name, credits) VALUES
(201, 'CS301', 'Modern Java & OOP',        4),
(202, 'CS302', 'Database Management Systems', 4),
(203, 'CS303', 'Spring Boot Microservices', 3),
(204, 'CS304', 'React & TypeScript UI',     3),
(205, 'CS305', 'Cloud & DevOps Essentials', 2); -- Intentionally left without enrollments to demonstrate LEFT JOIN

INSERT INTO Enrollment (enrollment_id, student_id, course_id, marks, enrolled_on) VALUES
(1,  101, 201, 92.50, '2026-08-01'),
(2,  101, 202, 88.00, '2026-08-01'),
(3,  102, 201, 78.00, '2026-08-02'),
(4,  102, 203, 84.50, '2026-08-02'),
(5,  103, 202, 52.00, '2026-08-03'),
(6,  104, 201, 61.00, '2026-08-03'),
(7,  105, 202, 91.00, '2026-08-04'),
(8,  105, 203, 87.00, '2026-08-04'),
(9,  106, 204, 74.50, '2026-08-05'),
(10, 107, 201, 45.00, '2026-08-05'),
(11, 108, 204, 95.00, '2026-08-06'),
(12, 109, 202, 68.00, '2026-08-06'),
(13, 110, 203, 81.00, '2026-08-07'),
(14, 110, 204, 79.00, '2026-08-07');