DROP DATABASE IF EXISTS ai_sql_validation_db;
CREATE DATABASE ai_sql_validation_db;
USE ai_sql_validation_db;

-- Schema & Known Test Dataset
CREATE TABLE categories (category_id INT PRIMARY KEY, category_name VARCHAR(50));
CREATE TABLE products (product_id INT PRIMARY KEY, category_id INT, product_name VARCHAR(50));
CREATE TABLE customers (customer_id INT PRIMARY KEY, full_name VARCHAR(50));
CREATE TABLE orders (order_id INT PRIMARY KEY, customer_id INT, order_status VARCHAR(20));
CREATE TABLE order_items (order_id INT, product_id INT, quantity INT, item_price DECIMAL(10,2));

CREATE TABLE donors (donor_id INT PRIMARY KEY, full_name VARCHAR(50));
CREATE TABLE blood_units (unit_id INT PRIMARY KEY, donor_id INT, collection_date DATE);

INSERT INTO categories VALUES (1, 'Electronics'), (2, 'Home & Kitchen'), (3, 'Books');
INSERT INTO products VALUES (10, 1, 'Laptop'), (20, 2, 'Mixer'), (30, 3, 'Novel');
INSERT INTO customers VALUES (1, 'Aarav'), (2, 'Meera'), (3, 'Vikram'), (4, 'Divya');

INSERT INTO orders VALUES
(101, 1, 'DELIVERED'),
(102, 2, 'DELIVERED'),
(103, 3, 'DELIVERED'),
(104, 4, 'DELIVERED'),
(105, 1, 'CANCELLED');

INSERT INTO order_items VALUES
(101, 10, 1, 30000.00), -- Aarav: 30,000 (Electronics)
(102, 10, 1, 15000.00), -- Meera: 15,000 (Electronics -> Total Electronics = 45,000)
(102, 20, 1,  5000.00), -- Meera: +5,000 = 20,000 (Home & Kitchen)
(103, 20, 1, 13000.00), -- Vikram: 13,000 (Home & Kitchen -> Total Home & Kitchen = 18,000)
(103, 30, 7,  1000.00), -- Vikram: +7,000 = 20,000 (Tie at Rank 2!)
(104, 30, 12, 1000.00), -- Divya: 12,000 (Rank 3)
(105, 10, 1, 10000.00); -- Cancelled (excluded)

INSERT INTO donors VALUES (1, 'Arun'), (2, 'Priya'), (3, 'Karthik');
INSERT INTO blood_units VALUES
(1, 1, '2026-01-10'), (2, 1, '2026-04-15'), (3, 1, '2026-08-01'), -- Arun: 3 donations, 130 days ago (ELIGIBLE)
(4, 2, '2026-02-01'), (5, 2, '2026-06-01'), (6, 2, '2026-11-15'), -- Priya: 3 donations, 24 days ago (INELIGIBLE)
(7, 3, '2026-05-01');                                             -- Karthik: 1 donation (INELIGIBLE)

-- REPORT 1 VERIFICATION (Expected: Electronics 45000.00, Home & Kitchen 18000.00)
SELECT c.category_id,
       c.category_name,
       COALESCE(SUM(oi.quantity * oi.item_price), 0.00) AS delivered_revenue
FROM categories c
LEFT JOIN products p ON c.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
                   AND o.order_status = 'DELIVERED'
GROUP BY c.category_id, c.category_name
HAVING COALESCE(SUM(oi.quantity * oi.item_price), 0.00) >= 15000.00
ORDER BY delivered_revenue DESC;

-- REPORT 2 VERIFICATION (Expected: Aarav #1, Meera & Vikram #2, Divya #3)
WITH ranked_customers AS (
    SELECT c.customer_id,
           c.full_name,
           SUM(oi.quantity * oi.item_price) AS total_spend,
           DENSE_RANK() OVER (ORDER BY SUM(oi.quantity * oi.item_price) DESC) AS spend_rank
    FROM customers c
    JOIN orders o ON c.customer_id = o.customer_id
    JOIN order_items oi ON o.order_id = oi.order_id
    WHERE o.order_status <> 'CANCELLED'
    GROUP BY c.customer_id, c.full_name
)
SELECT customer_id, full_name, total_spend, spend_rank
FROM ranked_customers
WHERE spend_rank <= 3
ORDER BY spend_rank ASC, full_name ASC;

-- REPORT 3 VERIFICATION (Expected: Arun only, 3 donations, 130 days_since_last)
SELECT d.donor_id,
       d.full_name,
       COUNT(u.unit_id) AS donation_count,
       MAX(u.collection_date) AS last_donation_date,
       DATEDIFF('2026-12-09', MAX(u.collection_date)) AS days_since_last
FROM donors d
JOIN blood_units u ON d.donor_id = u.donor_id
GROUP BY d.donor_id, d.full_name
HAVING COUNT(u.unit_id) >= 2
   AND DATEDIFF('2026-12-09', MAX(u.collection_date)) >= 90
ORDER BY days_since_last DESC;