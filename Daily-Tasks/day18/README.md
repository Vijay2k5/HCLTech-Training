# Day 18: Relational Database Concepts — Normalisation Workshop

**Git Commit:** `day-18: relational-database-concepts`  
**Done When:** Final database schema is normalized to **3NF** with clearly justified Primary, Candidate, and Foreign Keys, accompanied by an Entity-Relationship (ER) diagram.

---

## Overview

This repository folder (`day18-relational-database-concepts`) documents the **Normalisation Workshop**, transforming an unnormalized flat `college_registrations` spreadsheet (`0NF`) through **First Normal Form (`1NF`)**, **Second Normal Form (`2NF`)**, and **Third Normal Form (`3NF`)**. It eliminates insertion, update, and deletion anomalies, models `1:N` and `M:N` relationships using junction tables, and includes a MySQL DDL verification script (`schema_3nf.sql`).

---

## Key Concepts Covered

- **Relational Keys:**
  - **Primary Key (PK):** Minimal unique identifier for each row (`dept_code`, `student_id`, `faculty_id`, `course_code`, `reg_id`, and composite `(reg_id, course_code)`).
  - **Candidate Key (CK):** Alternative unique attributes enforced via `UNIQUE` constraints (`dept_name`, `student_email`, `course_title`, and `(student_id, semester)`).
  - **Foreign Key (FK):** Referential integrity constraints linking child tables to parent primary keys.
- **Step-by-Step Normalization (`1NF` → `2NF` → `3NF`):**
  - **1NF:** Splits comma-separated repeating groups (`course_codes`, `faculty_ids`, etc.) into atomic rows with composite key `(reg_id, course_code)`.
  - **2NF:** Removes partial dependencies on parts of the composite key by separating `registrations`, `courses`, and the `registration_courses` junction table.
  - **3NF:** Eliminates transitive dependencies (`reg_id → student_id → dept_code → dept_name` and `course_code → faculty_id → faculty_office`) by extracting `departments`, `students`, and `faculty`.
- **Cardinalities & Junction Tables:** Resolves the `M:N` relationship between `registrations` and `courses` through the `registration_courses` associative table.

---

## Project Structure

```text
day18-relational-database-concepts/
├── README.md
├── NORMALISATION_WORKSHOP.md
└── schema_3nf.sql