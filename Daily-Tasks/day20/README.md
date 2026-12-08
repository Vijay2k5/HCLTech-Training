# Day 20: SQL Joins & Aggregations

**Sprint:** Week 4 · Sprint 2 · Module 5  
**Git Commit:** `day-20: joins-aggregations`  
**Done When:** All 10 analytical queries run cleanly on MySQL with accurate row counts and zero duplicate fan-out errors.

---

## Overview

This repository folder (`day20-joins-aggregations`) builds a multi-table e-commerce database (`hcl_ecommerce_lab`) and answers **10 reporting questions** in `joins.sql` covering `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, emulated `FULL OUTER JOIN` (`LEFT JOIN` + `UNION` + `RIGHT JOIN`), self-joins, `GROUP BY`, `HAVING`, and `COUNT(*)` vs. `COUNT(col)`.

---

## Key Concepts Covered

- **Anti-Joins (`LEFT JOIN` + `IS NULL`):** Identifies orphan records such as customers with zero orders (`Q1`) and products never ordered (`Q8`).
- **Emulating `FULL OUTER JOIN` in MySQL:** Combines `LEFT JOIN` and `RIGHT JOIN` via `UNION` (`Q5`) to list all products and suppliers simultaneously, including unmatched items on both sides.
- **Self-Joins:** Joins `staff` to itself (`Q4`) to display employee–manager pairs while preserving top-level leadership via `LEFT JOIN`.
- **`WHERE` vs. `HAVING` & Fan-Out Prevention:** Filters row-level statuses (`WHERE o.status <> 'CANCELLED'`) before grouping, applies post-aggregation thresholds with `HAVING` (`Q3`, `Q10`), and uses `COUNT(DISTINCT o.order_id)` (`Q6`) to prevent multi-line order fan-out.
- **`COUNT(*)` vs. `COUNT(column)`:** Contrasts total row counts against non-null column counts on nullable attributes (`Q9`).

---

## Project Structure

```text
day20-joins-aggregations/
├── README.md
├── ecommerce_setup.sql
└── joins.sql