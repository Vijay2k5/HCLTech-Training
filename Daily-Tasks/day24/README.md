# Day 24: Assessment 2 — SQL Checkpoint

---

## Overview

This folder (`day24-assessment-2-sql`) contains the complete relational database implementation for **Assessment 2 — SQL Checkpoint** (`hcl_a2_parking_db`). It models a 3NF Smart Parking Slot Booking schema with declarative constraints, composite indexes, a reporting view, ≥ 20 seed rows per main table, 10 analytical business queries, multi-table ACID transaction demonstrations (`COMMIT` and `ROLLBACK`), and an AI-generated SQL validation audit (`AI_SQL_REVIEW.md`).

---

## Rubric Coverage Mapping (100 Marks)

| # | Criterion | Max Marks | Implementation in Repository |
| :- | :--- | :-: | :--- |
| **1** | **Schema design & normalisation** | 15 | 5 tables normalized to 3NF (`app_users`, `parking_zones`, `parking_slots`, `bookings`, `payments`) using `DECIMAL(10, 2)` for currency and `DATETIME` for timestamps |
| **2** | **Constraints & integrity** | 15 | Primary keys, composite `UNIQUE` keys, `CHECK` constraints (`hourly_rate > 0`, `end_time > start_time`, `paid_amount > 0`), and `FOREIGN KEY` actions (`ON DELETE RESTRICT`, `SET NULL`, `CASCADE`) |
| **3** | **CRUD & filtering** | 10 | Multi-row `INSERT` seed scripts (`≥ 20` rows per main table) and `SELECT` queries using `WHERE`, `IN`, `BETWEEN`, `LIKE`, `ORDER BY`, and `LIMIT` (`Q1`, `Q2`) |
| **4** | **Joins** | 15 | `INNER JOIN`, `LEFT JOIN` anti-join (`Q3`), `RIGHT JOIN` (`Q6`), and emulated `FULL OUTER JOIN` via `LEFT JOIN` + `UNION` + `RIGHT JOIN` (`Q7`) |
| **5** | **Aggregation** | 15 | `GROUP BY` with `COUNT(DISTINCT ...)`, `SUM`, `AVG`, conditional `CASE` aggregation, and `HAVING` post-aggregation filtering (`Q4`, `Q5`, `Q8`) |
| **6** | **Views & indexes** | 10 | Reporting view `vw_zone_revenue_report` (`Q9`) + 2 composite B-tree indexes (`idx_bookings_user_status_time`, `idx_slots_zone_type_status`) verified via `EXPLAIN` (`Q10`) |
| **7** | **Transactions** | 10 | Multi-table checkout workflow demonstrating atomic `COMMIT` alongside forced `CHECK`-constraint failure recovery via `ROLLBACK` |
| **8** | **Query readability** | 5 | Consistent SQL keyword casing, clear table aliases (`u`, `z`, `s`, `b`, `p`), and inline header comments per query |
| **9** | **AI-generated SQL validation** | 5 | Documented Copilot SQL defects (`WHERE` breaking `LEFT JOIN`, `COUNT(*)` vs `COUNT(col)`, missing `GROUP BY` columns) and corrected query in `AI_SQL_REVIEW.md` |

---

## Project Structure

```text
day24-assessment-2-sql/
├── README.md
├── schema.sql
├── seed.sql
├── queries.sql
└── AI_SQL_REVIEW.md