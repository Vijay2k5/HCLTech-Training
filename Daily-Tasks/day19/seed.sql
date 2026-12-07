-- =====================================================
--  Seed Data (seed.sql) -> 5 Depts + 25 Emps = 30 Rows
-- =====================================================

USE hcl_hr_lab;

-- 1. Insert 5 Departments
INSERT INTO departments (dept_id, dept_name, location, annual_budget) VALUES
(10, 'Engineering',      'Chennai',    25000000.00),
(20, 'Data & AI',        'Bengaluru',  18000000.00),
(30, 'Human Resources',  'Chennai',     6500000.00),
(40, 'Finance',          'Mumbai',      9000000.00),
(50, 'Cloud Operations', 'Hyderabad',  15000000.00);

-- 2. Insert 25 Employees (Department heads inserted first so manager_id FKs resolve cleanly)
INSERT INTO employees (emp_id, first_name, last_name, email, job_title, dept_id, manager_id, salary, hire_date, is_active) VALUES
-- Top-level Managers (manager_id IS NULL)
(101, 'Aarav',     'Subramanian', 'aarav.s@hcllab.com',     'VP of Engineering',       10, NULL, 185000.00, '2021-03-15', TRUE),
(102, 'Ananya',    'Krishnan',    'ananya.k@hcllab.com',    'Director of Data & AI',   20, NULL, 175000.00, '2021-06-01', TRUE),
(103, 'Meenakshi', 'Sundaram',    'meenakshi.s@hcllab.com', 'HR Head',                 30, NULL, 130000.00, '2020-11-10', TRUE),
(104, 'Raghav',    'Menon',       'raghav.m@hcllab.com',    'Finance Controller',      40, NULL, 155000.00, '2022-01-20', TRUE),
(105, 'Karthik',   'Narayanan',   'karthik.n@hcllab.com',   'Cloud Practice Lead',     50, NULL, 168000.00, '2021-09-12', TRUE),

-- Engineering (dept_id = 10)
(106, 'Arjun',     'Ramesh',      'arjun.r@hcllab.com',     'Senior Java Developer',   10, 101,  112000.00, '2022-04-18', TRUE),
(107, 'Divya',     'Bharathi',    'divya.b@hcllab.com',     'Full Stack Engineer',     10, 101,   94000.00, '2023-02-14', TRUE),
(108, 'Sanjay',    'Prakash',     'sanjay.p@hcllab.com',    'Backend Engineer',        10, 106,   82000.00, '2023-07-03', TRUE),
(109, 'Keerthana', 'Mohan',       'keerthana.m@hcllab.com', 'Junior Java Developer',   10, 106,   58000.00, '2024-08-01', TRUE),
(110, 'Vikram',    'Sethuraman',  'vikram.s@hcllab.com',    'Principal Architect',     10, 101,  148000.00, '2021-12-05', TRUE),
(111, 'Abinaya',   'Senthil',     'abinaya.s@hcllab.com',   'QA Automation Engineer',  10, 106,   72000.00, '2024-01-15', FALSE),

-- Data & AI (dept_id = 20)
(112, 'Bhavya',    'Natarajan',   'bhavya.n@hcllab.com',    'Lead ML Engineer',        20, 102,  135000.00, '2022-05-22', TRUE),
(113, 'Charan',    'Velmurugan',  'charan.v@hcllab.com',    'Data Engineer',           20, 102,   88000.00, '2023-04-10', TRUE),
(114, 'Aditi',     'Venkatesh',   'aditi.v@hcllab.com',     'Data Analyst',            20, 112,   66000.00, '2024-03-19', TRUE),
(115, 'Pranav',    'Gopal',       'pranav.g@hcllab.com',    'AI Research Engineer',    20, 112,  118000.00, '2023-09-25', TRUE),

-- Human Resources (dept_id = 30)
(116, 'Shruti',    'Balaji',      'shruti.b@hcllab.com',    'Senior Talent Partner',   30, 103,   76000.00, '2022-08-30', TRUE),
(117, 'Harish',    'Kumar',       'harish.k@hcllab.com',    'HR Operations Executive', 30, 103,   52000.00, '2024-06-11', TRUE),
(118, 'Nandini',   'Rajesh',      'nandini.r@hcllab.com',   'Learning Coordinator',    30, 103,   61000.00, '2023-11-02', FALSE),

-- Finance (dept_id = 40)
(119, 'Deepak',    'Chandran',    'deepak.c@hcllab.com',    'Senior Financial Analyst',40, 104,   98000.00, '2022-07-14', TRUE),
(120, 'Lavanya',   'Murugan',     'lavanya.m@hcllab.com',   'Payroll Specialist',      40, 104,   64000.00, '2023-05-17', TRUE),
(121, 'Ashwin',    'Srinivasan',  'ashwin.s@hcllab.com',    'Accounts Executive',      40, 119,   54000.00, '2024-09-09', TRUE),

-- Cloud Operations (dept_id = 50)
(122, 'Gokul',     'Krishnamoorthy','gokul.k@hcllab.com',   'Senior DevOps Engineer',  50, 105,  122000.00, '2022-02-28', TRUE),
(123, 'Swathi',    'Anand',       'swathi.a@hcllab.com',    'Site Reliability Eng',    50, 105,  108000.00, '2023-01-09', TRUE),
(124, 'Manoj',     'Selvam',      'manoj.s@hcllab.com',     'Cloud Support Engineer',  50, 122,   69000.00, '2024-04-22', TRUE),
(125, 'Akshaya',   'Devi',        'akshaya.d@hcllab.com',   'Kubernetes Admin',        50, 122,   91000.00, '2023-10-16', TRUE);