CREATE DATABASE ecommerce_reporting_db;
USE ecommerce_reporting_db;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(80) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    city VARCHAR(50) NOT NULL,
    signup_date DATE NOT NULL
);

CREATE TABLE categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    supplier_name VARCHAR(80) NOT NULL,
    contact_email VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL
);

CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    stock_qty INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    order_status ENUM('DELIVERED', 'SHIPPED', 'PENDING', 'CANCELLED') DEFAULT 'DELIVERED',
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    item_price DECIMAL(10, 2) NOT NULL CHECK (item_price > 0),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Internal E-Commerce Operations Staff (Self-referencing manager_id)
CREATE TABLE store_staff (
    staff_id INT PRIMARY KEY AUTO_INCREMENT,
    staff_name VARCHAR(80) NOT NULL,
    role_title VARCHAR(60) NOT NULL,
    manager_id INT NULL,
    CONSTRAINT fk_staff_manager FOREIGN KEY (manager_id) REFERENCES store_staff(staff_id)
);

-- ----------------------------------------------------------------------------
-- 2. SEED SAMPLE DATA
-- ----------------------------------------------------------------------------
INSERT INTO customers (customer_id, full_name, email, city, signup_date) VALUES
(1, 'Aarav Sharma', 'aarav.sharma@example.in', 'Bengaluru', '2025-01-10'),
(2, 'Priya Sundaram', 'priya.s@example.in', 'Chennai', '2025-02-14'),
(3, 'Karthik Subramanian', 'karthik.s@example.in', 'Coimbatore', '2025-03-05'),
(4, 'Meera Nair', 'meera.nair@example.in', 'Kochi', '2025-04-18'),
(5, 'Rohan Verma', 'rohan.v@example.in', 'Mumbai', '2025-05-22'),
(6, 'Divya Krishnan', 'divya.k@example.in', 'Hyderabad', '2025-06-30'),
(7, 'Nikhil Bhat', 'nikhil.bhat@example.in', 'Pune', '2025-07-12'); -- No orders yet

INSERT INTO categories (category_id, category_name) VALUES
(10, 'Electronics'),
(20, 'Home & Kitchen'),
(30, 'Books & Stationery'),
(40, 'Fitness & Outdoors');

INSERT INTO suppliers (supplier_id, supplier_name, contact_email, city) VALUES
(100, 'Apex Tech Distributors', 'sales@apextech.in', 'Bengaluru'),
(200, 'Kaveri Homeware Co.', 'orders@kaverihome.in', 'Chennai'),
(300, 'Deccan Print & Paper', 'supply@deccanprint.in', 'Hyderabad'),
(400, 'Western Ghats Gear', 'b2b@wggear.in', 'Pune');

INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
(1001, 'Noise-Cancelling Wireless Earbuds', 10, 100, 4500.00, 45),
(1002, '27-inch 4K IPS Monitor', 10, 100, 24000.00, 18),
(1003, 'Mechanical Gaming Keyboard', 10, 100, 6200.00, 30),
(1004, 'Stainless Steel Espresso Maker', 20, 200, 8500.00, 22),
(1005, 'Cast Iron Skillet 12-inch', 20, 200, 2400.00, 40),
(1006, 'Clean Code Paperback Edition', 30, 300, 750.00, 100),
(1007, 'Dot-Grid Hardcover Notebook', 30, 300, 450.00, 150),
(1008, 'Adjustable Dumbbell Set (20kg)', 40, 400, 5800.00, 15),
(1009, 'Trekking Backpack 45L', 40, 400, 3900.00, 25),
(1010, 'Smart Fitness Band Pro', 10, 100, 3200.00, 60); -- Never ordered yet

INSERT INTO orders (order_id, customer_id, order_date, order_status) VALUES
(5001, 1, '2026-08-05', 'DELIVERED'),
(5002, 2, '2026-08-12', 'DELIVERED'),
(5003, 1, '2026-09-01', 'DELIVERED'),
(5004, 3, '2026-09-15', 'SHIPPED'),
(5005, 4, '2026-10-03', 'DELIVERED'),
(5006, 2, '2026-10-20', 'DELIVERED'),
(5007, 5, '2026-11-08', 'PENDING'),
(5008, 3, '2026-11-25', 'CANCELLED');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, item_price) VALUES
(1, 5001, 1002, 1, 24000.00),
(2, 5001, 1003, 1, 6200.00),
(3, 5002, 1004, 1, 8500.00),
(4, 5002, 1005, 2, 2400.00),
(5, 5003, 1001, 2, 4500.00),
(6, 5004, 1008, 1, 5800.00),
(7, 5004, 1009, 1, 3900.00),
(8, 5005, 1006, 2, 750.00),
(9, 5005, 1007, 3, 450.00),
(10, 5006, 1001, 1, 4500.00),
(11, 5007, 1006, 1, 750.00),
(12, 5008, 1002, 1, 24000.00); -- Belongs to CANCELLED order 5008

INSERT INTO store_staff (staff_id, staff_name, role_title, manager_id) VALUES
(1, 'Lakshmi Venkatesh', 'VP of E-Commerce Operations', NULL),
(2, 'Arjun Menon', 'Fulfillment & Warehouse Lead', 1),
(3, 'Ananya Iyer', 'Catalog & Merchandising Lead', 1),
(4, 'Vikram Desai', 'Logistics Coordinator', 2),
(5, 'Sneha Patel', 'Inventory Specialist', 2),
(6, 'Pranav Shetty', 'Category Analyst', 3);


-- ----------------------------------------------------------------------------
-- 3. 10 REPORTING QUERIES
-- ----------------------------------------------------------------------------

-- Q1: Customers with NO orders placed yet (LEFT JOIN + IS NULL)
SELECT c.customer_id,
       c.full_name,
       c.email,
       c.city,
       c.signup_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;

-- Q2: Total revenue and units sold per product category (excluding CANCELLED orders)
SELECT cat.category_id,
       cat.category_name,
       COALESCE(SUM(oi.quantity), 0) AS total_units_sold,
       COALESCE(SUM(oi.quantity * oi.item_price), 0.00) AS total_revenue
FROM categories cat
LEFT JOIN products p ON cat.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id AND o.order_status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- Q3: Categories where the average order line-item value is greater than 5,000 (GROUP BY + HAVING)
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id) AS order_count,
       ROUND(AVG(oi.quantity * oi.item_price), 2) AS avg_line_order_value
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.order_status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.quantity * oi.item_price) > 5000.00
ORDER BY avg_line_order_value DESC;

-- Q4: Employee-Manager reporting pairs across store operations staff (SELF JOIN)
SELECT e.staff_id AS employee_id,
       e.staff_name AS employee_name,
       e.role_title AS employee_role,
       COALESCE(m.staff_name, 'Top-Level Executive (No Manager)') AS manager_name,
       COALESCE(m.role_title, 'N/A') AS manager_role
FROM store_staff e
LEFT JOIN store_staff m ON e.manager_id = m.staff_id
ORDER BY e.manager_id ASC, e.staff_id ASC;

-- Q5: Unified directory listing all Products and Suppliers in a single result set (UNION)
SELECT 'PRODUCT' AS entity_type,
       product_id AS entity_id,
       product_name AS entity_name,
       CONCAT('INR ', FORMAT(unit_price, 2)) AS details
FROM products
UNION
SELECT 'SUPPLIER' AS entity_type,
       supplier_id AS entity_id,
       supplier_name AS entity_name,
       CONCAT('City: ', city, ' | ', contact_email) AS details
FROM suppliers
ORDER BY entity_type ASC, entity_name ASC;

-- Q6: Customer Lifetime Spend & Order Count (multi-table LEFT JOIN + GROUP BY)
SELECT c.customer_id,
       c.full_name,
       c.city,
       COUNT(DISTINCT CASE WHEN o.order_status <> 'CANCELLED' THEN o.order_id END) AS valid_orders,
       COALESCE(SUM(CASE WHEN o.order_status <> 'CANCELLED' THEN oi.quantity * oi.item_price ELSE 0 END), 0.00) AS total_spent
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.full_name, c.city
ORDER BY total_spent DESC;

-- Q7: Products that have NEVER been purchased in any order (LEFT JOIN + IS NULL)
SELECT p.product_id,
       p.product_name,
       cat.category_name,
       p.unit_price,
       p.stock_qty
FROM products p
INNER JOIN categories cat ON p.category_id = cat.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL;

-- Q8: Repeat customers who have placed 2 or more non-cancelled orders (HAVING COUNT >= 2)
SELECT c.customer_id,
       c.full_name,
       c.email,
       COUNT(o.order_id) AS completed_orders
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_status <> 'CANCELLED'
GROUP BY c.customer_id, c.full_name, c.email
HAVING COUNT(o.order_id) >= 2
ORDER BY completed_orders DESC;

-- Q9: Supplier performance report: total catalog products, total units sold, and gross revenue
SELECT s.supplier_id,
       s.supplier_name,
       s.city,
       COUNT(DISTINCT p.product_id) AS catalog_products,
       COALESCE(SUM(CASE WHEN o.order_status <> 'CANCELLED' THEN oi.quantity ELSE 0 END), 0) AS units_sold,
       COALESCE(SUM(CASE WHEN o.order_status <> 'CANCELLED' THEN oi.quantity * oi.item_price ELSE 0 END), 0.00) AS supplier_revenue
FROM suppliers s
LEFT JOIN products p ON s.supplier_id = p.supplier_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id
GROUP BY s.supplier_id, s.supplier_name, s.city
ORDER BY supplier_revenue DESC;

-- Q10: Monthly sales summary showing order volume, distinct buyers, and total revenue
SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS sales_month,
       COUNT(DISTINCT o.order_id) AS total_orders,
       COUNT(DISTINCT o.customer_id) AS unique_customers,
       SUM(oi.quantity * oi.item_price) AS monthly_revenue
FROM orders o
INNER JOIN order_items oi ON o.order_id = oi.order_id
WHERE o.order_status <> 'CANCELLED'
GROUP BY DATE_FORMAT(o.order_date, '%Y-%m')
ORDER BY sales_month ASC;