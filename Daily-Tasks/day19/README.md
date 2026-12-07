# Day 19: SQL CRUD Operations & Safe Transactions

**Done When:** `schema.sql`, `seed.sql`, and `queries.sql` execute cleanly from scratch in MySQL without errors.

---

## Overview

This repository folder (`day19`) implements a relational HR database (`hcl_hr_lab`) in MySQL 8.0+, populates **30 seed rows** across `departments` (5 rows) and `employees` (25 rows), answers **12 filtering and sorting queries**, and demonstrates safe `UPDATE` and `DELETE` workflows wrapped inside explicit SQL transactions (`START TRANSACTION`, `ROLLBACK`, `COMMIT`).

---

## Key Concepts Covered

- **DDL vs. DML:** Schema creation (`CREATE DATABASE`, `CREATE TABLE`, `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`) separated cleanly from data manipulation (`INSERT`, `SELECT`, `UPDATE`, `DELETE`).
- **SQL Data Types:** Uses `DECIMAL(12, 2)` for exact currency representation, `DATE` for hire dates, `BOOLEAN` for active status, and `VARCHAR` with explicit lengths.
- **Query Filtering & Sorting:** Covers `WHERE`, `AND`/`OR`, `BETWEEN`, `IN`, `LIKE` wildcards, `IS NULL`, `DISTINCT`, `ORDER BY`, and pagination with `LIMIT` / `OFFSET`.
- **Safe Transaction Hygiene:** Previews target rows via `SELECT` before mutating data with `WHERE` predicates and verifies changes prior to `ROLLBACK` or `COMMIT`.

---

## Project Structure

```text
day19-crud-operations/
├── README.md
├── schema.sql
├── seed.sql
└── queries.sql