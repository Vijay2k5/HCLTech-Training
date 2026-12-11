USE hcl_ecommerce_lab;

-- ----------------------------------------------------------------------------
-- SQL Report 1: All customers and their count of DELIVERED orders (must show 0
-- for customers with no delivered orders — e.g., Divya, Eshan, Farah).
-- Known Ground Truth: 6 rows total (Aarav=2, Bhavya=2, Charan=0, Divya=0, Eshan=0, Farah=0)
-- ----------------------------------------------------------------------------
SELECT c.customer_id,
       c.full_name,
       COUNT(o.order_id) AS delivered_order_count
FROM customers c
LEFT JOIN orders o
       ON c.customer_id = o.customer_id
      AND o.status = 'DELIVERED'
GROUP BY c.customer_id, c.full_name
ORDER BY delivered_order_count DESC, c.customer_id ASC;

-- ----------------------------------------------------------------------------
-- SQL Report 2: Categories whose DELIVERED revenue exceeds Rs. 20,000
-- Known Ground Truth: 2 rows (Furniture = 43,500.00, Electronics = 32,500.00)
-- ----------------------------------------------------------------------------
SELECT cat.category_id,
       cat.category_name,
       SUM(oi.quantity * oi.sold_price) AS delivered_revenue
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status = 'DELIVERED'
GROUP BY cat.category_id, cat.category_name
HAVING SUM(oi.quantity * oi.sold_price) > 20000.00
ORDER BY delivered_revenue DESC;

-- ----------------------------------------------------------------------------
-- SQL Report 3: Per-customer order count AND total spend without join fan-out
-- Known Ground Truth: Aarav (2 orders, 30,800.00), Bhavya (2 orders, 47,000.00)
-- ----------------------------------------------------------------------------
SELECT c.customer_id,
       c.full_name,
       COUNT(DISTINCT o.order_id) AS delivered_orders,
       COALESCE(SUM(oi.quantity * oi.sold_price), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o
       ON c.customer_id = o.customer_id
      AND o.status = 'DELIVERED'
LEFT JOIN order_items oi
       ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.full_name
HAVING COUNT(DISTINCT o.order_id) > 0
ORDER BY total_spend DESC;