# Day 18 — Relational Database Design, ER Modeling & SQL Schema

## Overview
Designed and implemented a normalized relational database schema for the **Blood Bank Donor Management System**, translating domain entities and functional requirements (`FR-1` to `FR-6`) into an Entity-Relationship (ER) model, `schema.sql` DDL definitions, and `seed.sql` test datasets.

## Deliverables
- **`er-diagram.md` / ER Diagram** — Entity-Relationship model depicting entities, cardinalities, primary/foreign keys, and constraints.
- **`schema.sql`** — MySQL DDL script defining tables, data types, `CHECK` constraints, `ENUM` domains, and referential integrity (`ON DELETE` / `ON UPDATE` rules).
- **`seed.sql`** — Populated dataset with 20+ realistic records per core table covering edge cases (blood compatibility groups, donor cooling periods, expired/reserved units, and emergency requests).

## Key Concepts Practiced
- **Normalization (1NF → 3NF):** Eliminated repeating groups and transitive dependencies across users, donors, hospitals, blood inventory units, and transfusion requests.
- **Referential Integrity & Constraints:** Enforced domain validity via `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE` (unit barcodes, emails), `NOT NULL`, and `CHECK` constraints.
- **Cardinality Mapping:** Modeled `1:1` profile extensions (`users` → `donors` / `hospitals`) and `1:N` operational relationships (`donors` → `blood_units`, `hospitals` → `blood_requests`).

## How to Run
```bash
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql