# Question 2: Online Course Enrollment and Analytics Management System

## Overview
A relational database schema and analytical query suite built for an educational institution to manage student admissions, course catalogs, enrollments, and fee payments while enforcing ACID compliance and referential integrity.

## Database Schema Design
1. **`Student`**: Stores student profile information (`student_id` PK, `student_name`, `department`, `email` UNIQUE, `admission_date`).
2. **`Course`**: Stores course catalog details (`course_id` PK, `course_name`, `category`, `course_fee` CHECK `>= 0`).
3. **`Enrollment`**: Junction table linking students and courses (`enrollment_id` PK, `student_id` FK, `course_id` FK, `enrollment_date`, `status` CHECK).
4. **`Payment`**: Tracks fee transactions per enrollment (`payment_id` PK, `enrollment_id` FK, `amount` CHECK `> 0`, `payment_date`, `payment_status` CHECK).

## Project Structure
```text
question2-course-enrollment-sql/
├── course_enrollment_system.sql   # Complete DDL, DML, Queries, Views, Indexes & Transactions
└── Q2_README.md                   # Database documentation & execution guide
```

## Key SQL Implementations Included
* **Constraints:** `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE CASCADE` / `RESTRICT`), `UNIQUE`, and `CHECK` constraints.
* **Filtering & Joins:** Department filtering (`WHERE`), fee range filtering (`BETWEEN`), multi-course enrollment detection (`INNER JOIN` + `HAVING`), and unenrolled student discovery (`LEFT JOIN`).
* **Aggregations:** Course enrollment counts (`GROUP BY` + `COUNT()`), popular course filtering (`HAVING COUNT > 3`), and total collected revenue (`SUM()`).
* **Database Objects:**
  * `vw_student_enrollment_summary` (View combining student, course, enrollment, and payment statuses).
  * `idx_enrollment_student_course` (Composite index optimizing enrollment lookups).
* **ACID Transactions:** Explicit `START TRANSACTION`, `COMMIT`, and `ROLLBACK` demonstrations.

## How to Execute
### MySQL 8.0+
```bash
mysql -u root -p < course_enrollment_system.sql
```
Or open `course_enrollment_system.sql` inside **MySQL Workbench**, **DBeaver**, or **pgAdmin** (remove `USE course_enrollment_db;` if running on PostgreSQL) and execute the script sequentially.