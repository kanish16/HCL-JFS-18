-- Assignment 5 — COMMIT and ROLLBACK demonstration.
-- Uses a temporary table so test data is isolated and automatically discarded
-- when the SQLite connection closes. Run this file in one SQLite session.

DROP TABLE IF EXISTS temp.TransactionTest;
CREATE TEMP TABLE TransactionTest (
    test_id INTEGER PRIMARY KEY,
    note TEXT NOT NULL
);

BEGIN TRANSACTION;
INSERT INTO TransactionTest (test_id, note) VALUES (1, 'Committed change');
COMMIT;

BEGIN TRANSACTION;
INSERT INTO TransactionTest (test_id, note) VALUES (2, 'Rolled-back change');
ROLLBACK;

-- Only the committed row should be returned.
SELECT test_id, note
FROM TransactionTest
ORDER BY test_id;
