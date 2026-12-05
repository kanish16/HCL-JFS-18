# Day 21 — SQL Constraints, Composite Indexing (EXPLAIN), Views & Cascading Deletes

- **Deliverables:** `constraints.sql` + `EXPLAIN` before/after screenshots
- **Git Commit:** `day-21: views-indexing-constraints`

## Overview
Extended yesterday's `ecommerce_reporting_db` schema by adding explicit database-level integrity constraints (`CHECK`, `UNIQUE`, `NOT NULL`, `FOREIGN KEY`), proving every constraint rejects invalid data via negative test cases, optimizing multi-column filtering with a covering composite index verified via `EXPLAIN`, creating a reusable category sales reporting view (`vw_category_sales_summary`), and validating `ON DELETE RESTRICT` and `ON DELETE CASCADE` behaviors.

---

## 1. Constraints & Negative Verification Tests
Every constraint added to `ecommerce_reporting_db` was verified with an intentionally failing `INSERT` statement (executed via `mysql --force`):

|   #   | Target Table & Column  | Constraint Type / Name                                         | Invalid Input Tested                  | Expected MySQL Error                       |
|:-----:|:-----------------------|:---------------------------------------------------------------|:--------------------------------------|:-------------------------------------------|
| **1** | `products.unit_price`  | `CHECK (unit_price >= 1.00)` (`chk_products_unit_price`)       | `0.00` unit price                     | `ERROR 3819`: Check constraint violated    |
| **2** | `products.stock_qty`   | `CHECK (stock_qty >= 0)` (`chk_products_stock_qty`)            | `-5` stock quantity                   | `ERROR 3819`: Check constraint violated    |
| **3** | `customers.email`      | `UNIQUE` (`email`)                                             | Duplicate `'aarav.sharma@example.in'` | `ERROR 1062`: Duplicate entry              |
| **4** | `customers.email`      | `CHECK (email LIKE '%_@_%._%')` (`chk_customers_email_format`) | `'not-an-email-address'`              | `ERROR 3819`: Check constraint violated    |
| **5** | `customers.full_name`  | `NOT NULL`                                                     | `NULL` full name                      | `ERROR 1048`: Column cannot be null        |
| **6** | `orders.customer_id`   | `FOREIGN KEY` (`fk_order_customer`)                            | Non-existent `customer_id = 9999`     | `ERROR 1452`: Foreign key constraint fails |
| **7** | `order_items.quantity` | `CHECK (quantity BETWEEN 1 AND 100)` (`chk_order_items_qty`)   | Quantity `250` (`> 100`)              | `ERROR 3819`: Check constraint violated    |
| **8** | `orders.order_status`  | `ENUM` domain constraint                                       | `'LOST_IN_TRANSIT'`                   | `ERROR 1265`: Data truncated for column    |

---

## 2. Composite Indexing & `EXPLAIN` Comparison
Created a composite covering index (`idx_orders_cust_status_date`) on `orders(customer_id, order_status, order_date)` ordered with equality predicates first (`customer_id`, `order_status`) and the range predicate last (`order_date >= '2026-01-01'`).

| Execution Plan Metric | Before Composite Index              | After Composite Index                     | Impact                                                                              |
|:----------------------|:------------------------------------|:------------------------------------------|:------------------------------------------------------------------------------------|
| **`type`**            | `ref`                               | `range`                                   | Indexed range scan across equality + date bounds                                    |
| **`key`**             | `fk_order_customer` (single-column) | `idx_orders_cust_status_date` (composite) | Utilized all 3 filter columns                                                       |
| **`key_len`**         | `4` bytes                           | `9` bytes                                 | Covered `INT` + `ENUM` + `DATE` in index                                            |
| **`filtered`**        | `12.50%`                            | `100.00%`                                 | Eliminated post-fetch row filtering                                                 |
| **`Extra`**           | `Using where`                       | `Using where; Using index`                | **Covering Index Scan** (satisfied directly from B-Tree without reading table rows) |

---

## 3. Reporting View (`vw_category_sales_summary`)
Created `vw_category_sales_summary` to encapsulate a 4-table `LEFT JOIN` + `GROUP BY` aggregation across `categories`, `products`, `order_items`, and `orders` (excluding `CANCELLED` orders):
- Exposes `total_catalog_products`, `total_valid_orders`, `total_units_sold`, `gross_revenue`, and `avg_line_item_value` per category.

---

## 4. Cascading & Restricted Delete Verification
- **`ON DELETE RESTRICT` (`customers` → `orders`):** Attempting `DELETE FROM customers WHERE customer_id = 1` failed with `ERROR 1451`, protecting historical customer order records.
- **`ON DELETE CASCADE` (`orders` → `order_items`):** Deleting test order `9001` automatically deleted its `2` child line items (`items_before_delete = 2` → `items_after_cascade_delete = 0`).

---

## How to Run
```bash
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --force < "Daily Tasks\Day - 21\constraints.sql"