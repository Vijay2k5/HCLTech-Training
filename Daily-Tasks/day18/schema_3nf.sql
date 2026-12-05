CREATE DATABASE IF NOT EXISTS college_norm_lab;
USE college_norm_lab;

CREATE TABLE departments (
    dept_code VARCHAR(10) PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE students (
    student_id VARCHAR(15) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    student_email VARCHAR(120) NOT NULL UNIQUE,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_student_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE faculty (
    faculty_id VARCHAR(15) PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL,
    faculty_office VARCHAR(30) NOT NULL,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_faculty_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE courses (
    course_code VARCHAR(15) PRIMARY KEY,
    course_title VARCHAR(120) NOT NULL UNIQUE,
    credits INT NOT NULL CHECK (credits BETWEEN 1 AND 5),
    faculty_id VARCHAR(15) NOT NULL,
    CONSTRAINT fk_course_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

CREATE TABLE registrations (
    reg_id VARCHAR(15) PRIMARY KEY,
    student_id VARCHAR(15) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    fee_amount DECIMAL(10, 2) NOT NULL CHECK (fee_amount >= 0),
    payment_status ENUM('PENDING', 'PAID', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    CONSTRAINT uq_student_semester UNIQUE (student_id, semester),
    CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES students(student_id)
);

CREATE TABLE registration_courses (
    reg_id VARCHAR(15) NOT NULL,
    course_code VARCHAR(15) NOT NULL,
    grade VARCHAR(5) NULL,
    PRIMARY KEY (reg_id, course_code),
    CONSTRAINT fk_rc_reg FOREIGN KEY (reg_id) REFERENCES registrations(reg_id) ON DELETE CASCADE,
    CONSTRAINT fk_rc_course FOREIGN KEY (course_code) REFERENCES courses(course_code) ON DELETE RESTRICT
);