DROP DATABASE IF EXISTS hcl_hr_lab;
CREATE DATABASE hcl_hr_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hcl_hr_lab;

CREATE TABLE departments (
    dept_id INT PRIMARY KEY,
    dept_name VARCHAR(60) NOT NULL UNIQUE,
    location VARCHAR(60) NOT NULL,
    annual_budget DECIMAL(14, 2) NOT NULL CHECK (annual_budget >= 0)
);

CREATE TABLE employees (
    emp_id INT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    job_title VARCHAR(80) NOT NULL,
    dept_id INT NOT NULL,
    manager_id INT NULL,
    salary DECIMAL(12, 2) NOT NULL CHECK (salary > 0),
    hire_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id),
    CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(emp_id) ON DELETE SET NULL
);