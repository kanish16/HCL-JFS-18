-- ============================================================================
-- Day 21 Hands-on Task: Constraints, Composite Indexing (EXPLAIN), Views & Cascading Deletes
-- Deliverable: constraints.sql + EXPLAIN screenshots
-- Git Commit:  day-21: views-indexing-constraints
-- Done When:   Every constraint tested with a failing insert
-- ============================================================================

USE ecommerce_reporting_db;

-- ----------------------------------------------------------------------------
-- 1. ADD NAMED CONSTRAINTS TO YESTERDAY'S SCHEMA
-- ----------------------------------------------------------------------------

-- 1A. CHECK constraints on products (non-negative stock & minimum price)
ALTER TABLE products
    ADD CONSTRAINT chk_products_unit_price CHECK (unit_price >= 1.00),
    ADD CONSTRAINT chk_products_stock_qty CHECK (stock_qty >= 0);

-- 1B. CHECK & UNIQUE constraints on customers (basic email format + unique email)
ALTER TABLE customers
    ADD CONSTRAINT chk_customers_email_format CHECK (email LIKE '%_@_%._%');

-- 1C. CHECK constraints on order_items (quantity between 1 and 100, positive item_price)
ALTER TABLE order_items
    ADD CONSTRAINT chk_order_items_qty CHECK (quantity BETWEEN 1 AND 100),
    ADD CONSTRAINT chk_order_items_price CHECK (item_price > 0.00);

-- 1D. Reconfigure Foreign Keys for explicit Cascading & Restrict Delete behavior
--     - Deleting an ORDER automatically cascades to delete its ORDER_ITEMS
--     - Deleting a CUSTOMER with existing orders is RESTRICTED (blocked)
ALTER TABLE order_items
    DROP FOREIGN KEY fk_item_order;

ALTER TABLE order_items
    ADD CONSTRAINT fk_item_order
        FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

ALTER TABLE orders
    DROP FOREIGN KEY fk_order_customer;

ALTER TABLE orders
    ADD CONSTRAINT fk_order_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE;


-- ----------------------------------------------------------------------------
-- 2. PROVE EVERY CONSTRAINT REJECTS BAD DATA (NEGATIVE TESTS)
--    Run with `mysql -u root -p --force < constraints.sql` so MySQL logs each
--    expected ERROR 3819 / 1062 / 1452 / 1048 and continues executing.
-- ----------------------------------------------------------------------------

-- TEST 1 (Fails chk_products_unit_price): Negative or zero product price
INSERT INTO products (product_name, category_id, supplier_id, unit_price, stock_qty)
VALUES ('Invalid Zero-Price Gadget', 10, 100, 0.00, 10);
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_products_unit_price' is violated.

-- TEST 2 (Fails chk_products_stock_qty): Negative stock quantity
INSERT INTO products (product_name, category_id, supplier_id, unit_price, stock_qty)
VALUES ('Negative Stock Keyboard', 10, 100, 2500.00, -5);
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_products_stock_qty' is violated.

-- TEST 3 (Fails UNIQUE constraint on customers.email): Duplicate email address
INSERT INTO customers (full_name, email, city, signup_date)
VALUES ('Duplicate Aarav', 'aarav.sharma@example.in', 'Bengaluru', '2026-12-05');
-- Expected Error: ERROR 1062 (23000): Duplicate entry 'aarav.sharma@example.in' for key 'customers.email'

-- TEST 4 (Fails chk_customers_email_format): Malformed email without '@' or domain
INSERT INTO customers (full_name, email, city, signup_date)
VALUES ('Bad Email User', 'not-an-email-address', 'Chennai', '2026-12-05');
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_customers_email_format' is violated.

-- TEST 5 (Fails NOT NULL constraint on customers.full_name): NULL customer name
INSERT INTO customers (full_name, email, city, signup_date)
VALUES (NULL, 'nullname@example.in', 'Madurai', '2026-12-05');
-- Expected Error: ERROR 1048 (23000): Column 'full_name' cannot be null

-- TEST 6 (Fails Foreign Key fk_order_customer): Order referencing non-existent customer_id = 9999
INSERT INTO orders (customer_id, order_date, order_status)
VALUES (9999, '2026-12-05', 'PENDING');
-- Expected Error: ERROR 1452 (23000): Cannot add or update a child row: a foreign key constraint fails

-- TEST 7 (Fails chk_order_items_qty): Order quantity exceeding upper bound (> 100)
INSERT INTO order_items (order_id, product_id, quantity, item_price)
VALUES (5001, 1006, 250, 750.00);
-- Expected Error: ERROR 3819 (HY000): Check constraint 'chk_order_items_qty' is violated.

-- TEST 8 (Fails ENUM constraint on orders.order_status): Invalid status value
INSERT INTO orders (customer_id, order_date, order_status)
VALUES (1, '2026-12-05', 'LOST_IN_TRANSIT');
-- Expected Error: ERROR 1265 (01000): Data truncated for column 'order_status' at row 1


-- ----------------------------------------------------------------------------
-- 3. COMPOSITE INDEXING & EXPLAIN COMPARISON (BEFORE vs. AFTER)
-- ----------------------------------------------------------------------------

-- STEP 3A: Run EXPLAIN BEFORE adding the composite index (Take Screenshot #1)
-- Notice: 'type: ref' on single-column fk_order_customer and 'Extra: Using where'
EXPLAIN
SELECT order_id, customer_id, order_date, order_status
FROM orders
WHERE customer_id = 1
  AND order_status = 'DELIVERED'
  AND order_date >= '2026-01-01';

-- STEP 3B: Create a composite covering index matching equality + range filter order
CREATE INDEX idx_orders_cust_status_date
    ON orders (customer_id, order_status, order_date);

-- STEP 3C: Run EXPLAIN AFTER adding the composite index (Take Screenshot #2)
-- Notice: 'key: idx_orders_cust_status_date', 'type: range', and 'Extra: Using index' (covering index scan)
EXPLAIN
SELECT order_id, customer_id, order_date, order_status
FROM orders
WHERE customer_id = 1
  AND order_status = 'DELIVERED'
  AND order_date >= '2026-01-01';


-- ----------------------------------------------------------------------------
-- 4. REPORTING VIEW CREATION & VERIFICATION
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_category_sales_summary AS
SELECT cat.category_id,
       cat.category_name,
       COUNT(DISTINCT p.product_id) AS total_catalog_products,
       COUNT(DISTINCT o.order_id) AS total_valid_orders,
       COALESCE(SUM(oi.quantity), 0) AS total_units_sold,
       COALESCE(SUM(oi.quantity * oi.item_price), 0.00) AS gross_revenue,
       ROUND(COALESCE(AVG(oi.quantity * oi.item_price), 0.00), 2) AS avg_line_item_value
FROM categories cat
LEFT JOIN products p
       ON cat.category_id = p.category_id
LEFT JOIN order_items oi
       ON p.product_id = oi.product_id
LEFT JOIN orders o
       ON oi.order_id = o.order_id
      AND o.order_status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name;

-- Query the reporting view
SELECT *
FROM vw_category_sales_summary
ORDER BY gross_revenue DESC;


-- ----------------------------------------------------------------------------
-- 5. TEST CASCADING DELETES (ON DELETE CASCADE & ON DELETE RESTRICT)
-- ----------------------------------------------------------------------------

-- 5A. Verify ON DELETE RESTRICT prevents deleting Customer 1 (who has active orders)
DELETE FROM customers WHERE customer_id = 1;
-- Expected Error: ERROR 1451 (23000): Cannot delete or update a parent row: a foreign key constraint fails

-- 5B. Insert a temporary test order + 2 line items to prove ON DELETE CASCADE
INSERT INTO orders (order_id, customer_id, order_date, order_status)
VALUES (9001, 4, '2026-12-05', 'PENDING');

INSERT INTO order_items (order_id, product_id, quantity, item_price)
VALUES (9001, 1006, 2, 750.00),
       (9001, 1007, 1, 450.00);

-- Confirm parent order and 2 child order_items exist before delete
SELECT COUNT(*) AS items_before_delete FROM order_items WHERE order_id = 9001;

-- Delete the parent order (order_id = 9001)
DELETE FROM orders WHERE order_id = 9001;

-- Confirm child rows in order_items were automatically removed (returns 0)
SELECT COUNT(*) AS items_after_cascade_delete FROM order_items WHERE order_id = 9001;