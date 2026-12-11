# Assignment 5 — SQL and Database

This submission uses SQLite so the schema, sample data, queries, and transaction
demonstration can be run locally without a server.

## Files

- `sql\schema.sql` — creates the tables and primary/foreign-key constraints.
- `sql\sample_data.sql` — inserts 10 students, 5 courses, and 19 enrollments.
- `sql\transactions.sql` — demonstrates `COMMIT` and `ROLLBACK` in a temporary
  test table.
- `sql\queries.sql` — contains the requested `SELECT` examples.
- `schema-diagram.md` — entity relationships and keys.
- `query-outputs.txt` — results produced by running the SQL scripts against
  SQLite.

## Run

From this directory, start SQLite:

```text
sqlite3 assignment5.db
```

Then run these commands in the same SQLite session, in order:

```text
.read sql/schema.sql
.read sql/sample_data.sql
.read sql/transactions.sql
.read sql/queries.sql
```

`schema.sql` enables foreign keys and drops/recreates the assignment tables.
The transaction test uses a temporary table, so keep the same SQLite session
open while running `transactions.sql`; it leaves one committed row and rolls
back the second.

## Normalization

The design separates students, courses, and enrollments. Student details are
stored once in `Student`, course details once in `Course`, and the many-to-many
relationship is represented by `Enrollment`. The enrollment row contains only
relationship-specific facts (date and grade), and a unique constraint prevents
the same student from being enrolled in the same course twice. This avoids
repeating student or course details and reduces update, insertion, and deletion
anomalies.

## Transaction behavior

The transaction script inserts a test record and commits it, then inserts
another test record and rolls that change back. Its final query shows only the
committed record. `COMMIT` makes the current transaction's changes persistent;
`ROLLBACK` discards changes made since the transaction began.
