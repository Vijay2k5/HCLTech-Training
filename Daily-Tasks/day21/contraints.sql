-- ============================================================================
-- Day 21: Views, Indexing & Constraints (constraints.sql)
-- Prerequisite: Run Day 20's ecommerce_setup.sql first to create hcl_ecommerce_lab
-- ============================================================================

USE hcl_ecommerce_lab;

-- ============================================================================
-- PART 1: Add Constraints (NOT NULL, DEFAULT, UNIQUE, CHECK, Foreign Keys)
-- ============================================================================

-- 1A. Add DEFAULT & NOT NULL columns on orders and products
ALTER TABLE orders
    ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN discount_pct DECIMAL(5, 2) NOT NULL DEFAULT 0.00;

ALTER TABLE products
    ADD COLUMN sku VARCHAR(30) NULL,
    ADD COLUMN stock_qty INT NOT NULL DEFAULT 10;

-- Populate unique SKUs for existing products before adding UNIQUE constraint
UPDATE products SET sku = CONCAT('SKU-', product_id);

ALTER TABLE products
    MODIFY COLUMN sku VARCHAR(30) NOT NULL,
    ADD CONSTRAINT uq_products_sku UNIQUE (sku),
    ADD CONSTRAINT chk_products_price CHECK (unit_price > 0),
    ADD CONSTRAINT chk_products_stock CHECK (stock_qty >= 0);

-- 1B. Add CHECK constraint on orders discount range (0% to 50%)
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_discount CHECK (discount_pct BETWEEN 0.00 AND 50.00);

-- 1C. Reconfigure Foreign Keys with explicit ON DELETE behaviors:
--     - order_items -> orders: ON DELETE CASCADE (deleting an order removes its line items)
--     - products -> suppliers: ON DELETE SET NULL (deleting a supplier unlinks products)
--     - orders -> customers: ON DELETE RESTRICT (cannot delete a customer who has orders)

ALTER TABLE order_items DROP FOREIGN KEY fk_oi_ord;
ALTER TABLE order_items
    ADD CONSTRAINT fk_oi_ord
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE;

ALTER TABLE products DROP FOREIGN KEY fk_prod_sup;
ALTER TABLE products
    ADD CONSTRAINT fk_prod_sup
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
    ON DELETE SET NULL;

ALTER TABLE orders DROP FOREIGN KEY fk_ord_cust;
ALTER TABLE orders
    ADD CONSTRAINT fk_ord_cust
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
    ON DELETE RESTRICT;


-- ============================================================================
-- PART 2: Prove Every Constraint Rejects Bad Data (Expected Failing Statements)
-- ============================================================================

-- Test 2.1: CHECK constraint rejection (negative unit_price -> Error 3819)
INSERT INTO products (product_id, product_name, sku, category_id, supplier_id, unit_price, stock_qty)
VALUES (901, 'Broken Price Item', 'SKU-901', 1, 10, -250.00, 5);

-- Test 2.2: CHECK constraint rejection (discount_pct > 50% -> Error 3819)
INSERT INTO orders (order_id, customer_id, order_date, status, discount_pct)
VALUES (9001, 1, '2026-12-05', 'SHIPPED', 75.00);

-- Test 2.3: UNIQUE constraint rejection (duplicate SKU 'SKU-101' -> Error 1062)
INSERT INTO products (product_id, product_name, sku, category_id, supplier_id, unit_price, stock_qty)
VALUES (902, 'Duplicate Keyboard', 'SKU-101', 1, 10, 3200.00, 12);

-- Test 2.4: NOT NULL constraint rejection (NULL product_name -> Error 1048)
INSERT INTO products (product_id, product_name, sku, category_id, supplier_id, unit_price, stock_qty)
VALUES (903, NULL, 'SKU-903', 1, 10, 1500.00, 4);

-- Test 2.5: FOREIGN KEY constraint rejection (non-existent category_id = 999 -> Error 1452)
INSERT INTO products (product_id, product_name, sku, category_id, supplier_id, unit_price, stock_qty)
VALUES (904, 'Orphan Category Item', 'SKU-904', 999, 10, 1500.00, 4);


-- ============================================================================
-- PART 3: Composite Index & EXPLAIN Comparison (Before vs. After)
-- ============================================================================

-- Query pattern: filter orders by (customer_id, status) and sort/filter by order_date
-- STEP 3A: Run EXPLAIN BEFORE adding composite index (expect type = ref/ALL + Using where/filesort)
EXPLAIN
SELECT order_id, customer_id, status, order_date
FROM orders
WHERE customer_id = 1
  AND status = 'DELIVERED'
  AND order_date >= '2026-11-01';

-- STEP 3B: Create composite B-tree index matching equality columns first, range column last
CREATE INDEX idx_orders_cust_status_date
    ON orders (customer_id, status, order_date);

-- STEP 3C: Run EXPLAIN AFTER adding composite index
-- Expect: key = idx_orders_cust_status_date, type = range, Extra = Using index (covering index!)
EXPLAIN
SELECT order_id, customer_id, status, order_date
FROM orders
WHERE customer_id = 1
  AND status = 'DELIVERED'
  AND order_date >= '2026-11-01';


-- ============================================================================
-- PART 4: Reporting View & Security View
-- ============================================================================

-- 4A. Reporting View: Customer Order & Spend Summary (hides join complexity)
CREATE OR REPLACE VIEW vw_customer_sales_summary AS
SELECT c.customer_id,
       c.full_name,
       c.city,
       COUNT(DISTINCT o.order_id) AS total_orders,
       COALESCE(SUM(oi.quantity), 0) AS total_units,
       COALESCE(SUM(oi.quantity * oi.sold_price), 0.00) AS gross_revenue
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id AND o.status <> 'CANCELLED'
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.full_name, c.city;

-- 4B. Security View: Masks customer email & phone PII for support analysts
CREATE OR REPLACE VIEW vw_customer_public_directory AS
SELECT customer_id,
       full_name,
       city,
       CONCAT(LEFT(email, 2), '***@', SUBSTRING_INDEX(email, '@', -1)) AS masked_email,
       CASE
           WHEN phone IS NULL THEN 'NOT PROVIDED'
           ELSE CONCAT('XXXXXX', RIGHT(phone, 4))
       END AS masked_phone
FROM customers;

-- Query both views
SELECT * FROM vw_customer_sales_summary ORDER BY gross_revenue DESC;
SELECT * FROM vw_customer_public_directory ORDER BY customer_id;


-- ============================================================================
-- PART 5: Test Cascading Deletes (RESTRICT, SET NULL, CASCADE)
-- ============================================================================

START TRANSACTION;

-- 5A. ON DELETE RESTRICT: Attempting to delete Customer 1 (who has orders) MUST FAIL (Error 1451)
DELETE FROM customers WHERE customer_id = 1;

-- 5B. ON DELETE SET NULL: Deleting Supplier 20 sets supplier_id = NULL on Products 103 & 104
SELECT product_id, product_name, supplier_id FROM products WHERE supplier_id = 20;
DELETE FROM suppliers WHERE supplier_id = 20;
SELECT product_id, product_name, supplier_id FROM products WHERE product_id IN (103, 104);

-- 5C. ON DELETE CASCADE: Deleting Order 1005 automatically deletes its child row in order_items
SELECT * FROM order_items WHERE order_id = 1005;
DELETE FROM orders WHERE order_id = 1005;
SELECT * FROM order_items WHERE order_id = 1005; -- Returns 0 rows

-- Roll back demo deletes so seed state stays intact
ROLLBACK;