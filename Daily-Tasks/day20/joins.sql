-- ============================================================================
-- Day 20: Joins & Aggregations - 10 Reporting Questions (joins.sql)
-- ============================================================================

USE hcl_ecommerce_lab;

-- Q1: Customers with NO orders (LEFT JOIN + IS NULL anti-join pattern)
-- Expected: Eshan Krishnan (5), Farah Siddiqui (6)
SELECT c.customer_id,
       c.full_name,
       c.email,
       c.city
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q2: Total revenue and units sold per category (excluding CANCELLED orders)
SELECT cat.category_name,
       COALESCE(SUM(oi.quantity), 0) AS total_units_sold,
       COALESCE(SUM(oi.quantity * oi.sold_price), 0.00) AS total_revenue
FROM categories cat
LEFT JOIN products p ON cat.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id AND o.status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- Q3: Categories where average order line item value exceeds Rs. 10,000 (HAVING)
SELECT cat.category_name,
       COUNT(oi.order_item_id) AS line_items,
       ROUND(AVG(oi.quantity * oi.sold_price), 2) AS avg_line_value
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.quantity * oi.sold_price) > 10000.00
ORDER BY avg_line_value DESC;

-- Q4: Employee-Manager reporting pairs including top-level VP (Self-Join via LEFT JOIN)
SELECT e.staff_id AS employee_id,
       e.staff_name AS employee_name,
       e.role_title AS employee_role,
       COALESCE(m.staff_name, 'TOP LEVEL (No Manager)') AS manager_name,
       m.role_title AS manager_role
FROM staff e
LEFT JOIN staff m ON e.manager_id = m.staff_id
ORDER BY e.staff_id;

-- Q5: Full list of ALL products and ALL suppliers, even unmatched on either side
-- Emulates FULL OUTER JOIN in MySQL using LEFT JOIN + UNION + RIGHT JOIN
SELECT p.product_id,
       p.product_name,
       s.supplier_id,
       s.supplier_name,
       s.country
FROM products p
LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
UNION
SELECT p.product_id,
       p.product_name,
       s.supplier_id,
       s.supplier_name,
       s.country
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
ORDER BY product_id IS NULL, product_id, supplier_id;

-- Q6: Customer order summary (avoiding duplicate row fan-out by counting DISTINCT orders)
SELECT c.customer_id,
       c.full_name,
       COUNT(DISTINCT o.order_id) AS valid_order_count,
       COALESCE(SUM(oi.quantity * oi.sold_price), 0.00) AS lifetime_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id AND o.status <> 'CANCELLED'
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.full_name
ORDER BY lifetime_spend DESC;

-- Q7: RIGHT JOIN demonstration - show all suppliers and count of products supplied
SELECT s.supplier_id,
       s.supplier_name,
       s.country,
       COUNT(p.product_id) AS product_count
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
GROUP BY s.supplier_id, s.supplier_name, s.country
ORDER BY product_count DESC, s.supplier_id;

-- Q8: Products that have NEVER been ordered (anti-join across products -> order_items)
SELECT p.product_id,
       p.product_name,
       cat.category_name,
       p.unit_price
FROM products p
INNER JOIN categories cat ON p.category_id = cat.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL;

-- Q9: Demonstrating COUNT(*) vs COUNT(column) on nullable phone numbers by city
SELECT city,
       COUNT(*) AS total_customers,
       COUNT(phone) AS customers_with_phone,
       COUNT(*) - COUNT(phone) AS missing_phone_count
FROM customers
GROUP BY city
ORDER BY total_customers DESC;

-- Q10: High-value orders (order total > Rs. 15,000) with customer name and item count
SELECT o.order_id,
       o.order_date,
       c.full_name AS customer_name,
       o.status,
       COUNT(oi.order_item_id) AS distinct_lines,
       SUM(oi.quantity * oi.sold_price) AS order_total
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY o.order_id, o.order_date, c.full_name, o.status
HAVING SUM(oi.quantity * oi.sold_price) > 15000.00
ORDER BY order_total DESC;