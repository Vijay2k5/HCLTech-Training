-- ====================================================================
--  CRUD Operations - 12 Filtering/Sorting Queries + Safe Transactions
-- ====================================================================

USE hcl_hr_lab;

-- Q1: List all active employees in Engineering (dept_id = 10) ordered by salary descending
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE dept_id = 10 AND is_active = TRUE
ORDER BY salary DESC;

-- Q2: Find employees earning a salary BETWEEN 70,000 and 120,000 (inclusive)
SELECT emp_id, first_name, last_name, salary
FROM employees
WHERE salary BETWEEN 70000.00 AND 120000.00
ORDER BY salary ASC;

-- Q3: Find all employees whose first name starts with 'A' (LIKE 'A%')
SELECT emp_id, first_name, last_name, email, dept_id
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY first_name ASC;

-- Q4: Retrieve employees belonging to departments 10, 20, or 50 using IN
SELECT emp_id, first_name, last_name, dept_id, job_title
FROM employees
WHERE dept_id IN (10, 20, 50)
ORDER BY dept_id ASC, last_name ASC;

-- Q5: Identify top-level department heads who do not report to any manager (IS NULL)
SELECT emp_id, first_name, last_name, job_title, dept_id
FROM employees
WHERE manager_id IS NULL;

-- Q6: List the top 5 highest-paid active employees across the company (ORDER BY + LIMIT)
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE is_active = TRUE
ORDER BY salary DESC
LIMIT 5;

-- Q7: Find employees hired in calendar year 2023 using BETWEEN on DATE
SELECT emp_id, first_name, last_name, hire_date, job_title
FROM employees
WHERE hire_date BETWEEN '2023-01-01' AND '2023-12-31'
ORDER BY hire_date ASC;

-- Q8: Find all inactive employees OR employees earning less than 60,000
SELECT emp_id, first_name, last_name, salary, is_active
FROM employees
WHERE is_active = FALSE OR salary < 60000.00
ORDER BY is_active ASC, salary ASC;

-- Q9: Search for all 'Senior' or 'Lead' roles using LIKE pattern matching
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Senior%' OR job_title LIKE '%Lead%'
ORDER BY salary DESC;

-- Q10: List departments NOT located in 'Chennai' with annual budget > 10,000,000
SELECT dept_id, dept_name, location, annual_budget
FROM departments
WHERE location <> 'Chennai' AND annual_budget > 10000000.00
ORDER BY annual_budget DESC;

-- Q11: Pagination query - fetch page 2 of active employees sorted by emp_id (5 rows per page)
SELECT emp_id, first_name, last_name, job_title
FROM employees
WHERE is_active = TRUE
ORDER BY emp_id ASC
LIMIT 5 OFFSET 5;

-- Q12: List distinct job titles sorted alphabetically
SELECT DISTINCT job_title
FROM employees
ORDER BY job_title ASC;

-- ============================================================================
-- PART B: Practising Safe UPDATE and DELETE Inside Transactions
-- ============================================================================

-- Practice 1: Safe UPDATE with ROLLBACK (verifying affected rows before committing)
START TRANSACTION;

-- Always preview target rows with SELECT first before running UPDATE/DELETE!
SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 30 AND is_active = TRUE;

UPDATE employees
SET salary = ROUND(salary * 1.10, 2)
WHERE dept_id = 30 AND is_active = TRUE;

-- Verify updated values
SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 30 AND is_active = TRUE;

-- Undo test salary hike cleanly
ROLLBACK;

-- Practice 2: Safe UPDATE + DELETE with COMMIT
START TRANSACTION;

-- Promote Keerthana (emp_id = 109) to Java Developer with revised salary
UPDATE employees
SET job_title = 'Java Developer',
    salary = 68000.00
WHERE emp_id = 109;

-- Safely remove a specific inactive record using primary key WHERE clause
DELETE FROM employees
WHERE emp_id = 118 AND is_active = FALSE;

COMMIT;

-- Final verification check
SELECT COUNT(*) AS remaining_employees FROM employees;