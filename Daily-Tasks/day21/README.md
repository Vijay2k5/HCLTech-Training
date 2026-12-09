# Day 21: Views, Indexing & Constraints

---

## Overview

This folder (`day21-views-indexing-constraints`) hardens the Day 20 e-commerce database (`hcl_ecommerce_lab`) with declarative integrity constraints, adds a covering composite index verified via `EXPLAIN`, exposes reusable reporting and PII-masking views, and tests referential `ON DELETE` actions inside a transaction.

---

## Key Concepts Covered

- **Declarative Constraints:** `CHECK` (positive prices, non-negative stock, 0–50% discount bounds), `UNIQUE` (product SKU), `NOT NULL`, `DEFAULT` (`CURRENT_TIMESTAMP`, default stock/discount), and `FOREIGN KEY` constraints.
- **Referential `ON DELETE` Actions:**
  - `ON DELETE CASCADE` (`order_items` $\to$ `orders`): Deleting an order automatically removes its child line items.
  - `ON DELETE SET NULL` (`products` $\to$ `suppliers`): Removing a supplier preserves catalog products with `supplier_id = NULL`.
  - `ON DELETE RESTRICT` (`orders` $\to$ `customers`): Blocks deletion of any customer who has existing order history.
- **Composite B-Tree Indexing & `EXPLAIN`:** Creates `idx_orders_cust_status_date (customer_id, status, order_date)` following the equality-first, range-last rule and compares `EXPLAIN` before (`type: ref`, `Using where`) vs. after (`type: range`, `Using index`).
- **Database Views:** Creates `vw_customer_sales_summary` for simplified revenue reporting and `vw_customer_public_directory` for PII masking (`masked_email`, `masked_phone`).

---

## How to Run

1. Ensure Day 20's `ecommerce_setup.sql` has been loaded into MySQL.
2. Execute `constraints.sql` with `--force` so expected constraint failures are logged while all sections complete:
   ```bash
   mysql --force -u root -p < constraints.sql