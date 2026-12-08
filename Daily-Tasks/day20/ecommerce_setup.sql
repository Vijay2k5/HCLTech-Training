-- ============================================================================
-- Day 20: Joins & Aggregations - E-Commerce Sample Database (ecommerce_setup.sql)
-- ============================================================================

DROP DATABASE IF EXISTS hcl_ecommerce_lab;
CREATE DATABASE hcl_ecommerce_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hcl_ecommerce_lab;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    city VARCHAR(60) NOT NULL,
    phone VARCHAR(20) NULL -- Intentionally nullable to demonstrate COUNT(*) vs COUNT(col)
);

CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    country VARCHAR(60) NOT NULL
);

CREATE TABLE categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NULL, -- Nullable so FULL OUTER JOIN shows unassigned products
    unit_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_prod_cat FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_sup FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    status ENUM('DELIVERED', 'SHIPPED', 'CANCELLED') NOT NULL,
    CONSTRAINT fk_ord_cust FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    sold_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_oi_ord FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_oi_prod FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE staff (
    staff_id INT PRIMARY KEY,
    staff_name VARCHAR(80) NOT NULL,
    role_title VARCHAR(80) NOT NULL,
    manager_id INT NULL,
    CONSTRAINT fk_staff_mgr FOREIGN KEY (manager_id) REFERENCES staff(staff_id)
);

-- Seed Data
INSERT INTO customers VALUES
(1, 'Aarav Subramanian', 'aarav@shop.com',   'Chennai',   '9840011111'),
(2, 'Bhavya Natarajan',  'bhavya@shop.com',  'Bengaluru', '9840022222'),
(3, 'Charan Velmurugan', 'charan@shop.com',  'Hyderabad', NULL),
(4, 'Divya Bharathi',    'divya@shop.com',   'Chennai',   '9840044444'),
(5, 'Eshan Krishnan',    'eshan@shop.com',   'Mumbai',    NULL),          -- No orders
(6, 'Farah Siddiqui',    'farah@shop.com',   'Pune',      '9840066666');  -- No orders

INSERT INTO suppliers VALUES
(10, 'TechSource India',   'India'),
(20, 'Nordic Home Co.',    'Sweden'),
(30, 'Apex Stationery',    'India'),
(40, 'Unused Vendor Ltd.', 'Germany'); -- Supplier with zero products

INSERT INTO categories VALUES
(1, 'Electronics'),
(2, 'Furniture'),
(3, 'Accessories'),
(4, 'Books'); -- Category with zero sales

INSERT INTO products VALUES
(101, 'Mechanical Keyboard', 1, 10,   3500.00),
(102, '27-inch 4K Monitor',  1, 10,  22000.00),
(103, 'Ergonomic Chair',     2, 20,  14500.00),
(104, 'Standing Desk',       2, 20,  26000.00),
(105, 'USB-C Multi Hub',     3, 10,   1800.00),
(106, 'Clean Code Hardcover',4, NULL, 2400.00); -- Product with no assigned supplier

INSERT INTO orders VALUES
(1001, 1, '2026-11-02', 'DELIVERED'),
(1002, 1, '2026-11-15', 'DELIVERED'),
(1003, 2, '2026-11-18', 'DELIVERED'),
(1004, 3, '2026-11-22', 'SHIPPED'),
(1005, 4, '2026-11-25', 'CANCELLED'),
(1006, 2, '2026-12-01', 'DELIVERED');

INSERT INTO order_items VALUES
(1, 1001, 101, 2,  3500.00), -- 7,000
(2, 1001, 105, 1,  1800.00), -- 1,800
(3, 1002, 102, 1, 22000.00), -- 22,000
(4, 1003, 103, 2, 14500.00), -- 29,000
(5, 1004, 104, 1, 26000.00), -- 26,000
(6, 1005, 105, 3,  1800.00), -- 5,400 (Cancelled order)
(7, 1006, 101, 1,  3500.00), -- 3,500
(8, 1006, 103, 1, 14500.00); -- 14,500

INSERT INTO staff VALUES
(501, 'Meenakshi Sundaram', 'VP of Operations',      NULL),
(502, 'Karthik Narayanan',  'Fulfillment Manager',   501),
(503, 'Raghav Menon',       'Procurement Lead',      501),
(504, 'Ananya Krishnan',    'Warehouse Supervisor',  502),
(505, 'Sanjay Prakash',     'Dispatch Coordinator',  502);