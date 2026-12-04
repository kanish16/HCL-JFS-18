# Day 20 — SQL Joins, Aggregations, HAVING & UNION Reporting

- **Deliverable:** `joins.sql`
- **Git Commit:** `day-20: joins-aggregations`

## Overview
Built the `ecommerce_reporting_db` relational database in MySQL to model an end-to-end e-commerce platform and its internal operations team, seeded realistic test datasets with edge cases (inactive customers, unsold catalog items, cancelled orders, and multi-tier management), and executed 10 analytical reporting queries covering multi-table joins, aggregations, `HAVING` filters, self-joins, and `UNION` directories.

## Database Schema & Seed Summary
| Table         |  Rows  | Key Columns & Relationships                                                                          |
|:--------------|:------:|:-----------------------------------------------------------------------------------------------------|
| `customers`   |   7    | `customer_id` (PK), `full_name`, `email` (`UNIQUE`), `city`, `signup_date`                           |
| `categories`  |   4    | `category_id` (PK), `category_name` (`UNIQUE`)                                                       |
| `suppliers`   |   4    | `supplier_id` (PK), `supplier_name`, `contact_email`, `city`                                         |
| `products`    |   10   | `product_id` (PK), `product_name`, `category_id` (FK), `supplier_id` (FK), `unit_price`, `stock_qty` |
| `orders`      |   8    | `order_id` (PK), `customer_id` (FK), `order_date`, `order_status` (`ENUM`)                           |
| `order_items` |   12   | `order_item_id` (PK), `order_id` (FK), `product_id` (FK), `quantity`, `item_price`                   |
| `store_staff` |   6    | `staff_id` (PK), `staff_name`, `role_title`, `manager_id` (Self-Referencing FK → `store_staff`)      |

## Reporting Queries Covered (10 Scenarios)
1. **Inactive Customers (`LEFT JOIN` + `IS NULL`):** Identifies registered customers who have placed zero orders (`Nikhil Bhat`).
2. **Revenue per Category (`LEFT JOIN` + `GROUP BY`):** Calculates total units sold and gross revenue across all categories while excluding `CANCELLED` orders.
3. **High-Value Category Filtering (`GROUP BY` + `HAVING`):** Filters product categories whose average order line-item value exceeds `5,000.00`.
4. **Employee–Manager Hierarchy (`SELF JOIN`):** Pairs each `store_staff` member with their direct manager, gracefully handling the top-level executive (`manager_id IS NULL`).
5. **Unified Catalog & Vendor Directory (`UNION`):** Combines `products` and `suppliers` into a single normalized result set with entity type tags and formatted metadata.
6. **Customer Lifetime Value (`Multi-Table LEFT JOIN` + `GROUP BY`):** Ranks all customers by valid order count and cumulative spend using conditional aggregation (`CASE WHEN`).
7. **Unsold Inventory Audit (`LEFT JOIN` + `IS NULL`):** Flags catalog items that have never appeared in any order (`Smart Fitness Band Pro`).
8. **Repeat Buyer Identification (`HAVING COUNT >= 2`):** Lists loyal customers with two or more non-cancelled orders.
9. **Supplier Performance Scorecard (`LEFT JOIN` + `COUNT(DISTINCT)`):** Summarizes catalog size, units sold, and revenue generated per supplier.
10. **Monthly Sales Trend (`DATE_FORMAT` + `GROUP BY`):** Aggregates monthly order volume, unique buyers, and total revenue chronologically.

## How to Run
```bash
mysql -u root -p < "Daily Tasks/Day - 20/joins.sql"