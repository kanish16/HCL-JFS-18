DROP DATABASE IF EXISTS bank_transfer_lab;
CREATE DATABASE bank_transfer_lab;
USE bank_transfer_lab;

-- ----------------------------------------------------------------------------
-- 1. SCHEMA & INITIAL SEED DATA (Total System Balance = 15,000.00)
-- ----------------------------------------------------------------------------
CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    holder_name VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL CHECK (balance >= 0.00)
);

CREATE TABLE transfer_audit_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account INT NOT NULL,
    to_account INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO accounts (account_id, holder_name, balance) VALUES
(101, 'Aarav Sharma', 10000.00),
(102, 'Meera Nair',    5000.00);

SELECT * FROM accounts;
SELECT SUM(balance) AS total_bank_balance FROM accounts;


-- ----------------------------------------------------------------------------
-- 2. PART A: SUCCESSFUL TRANSFER WITH COMMIT (101 -> 102 : 2,000.00)
-- ----------------------------------------------------------------------------
START TRANSACTION;

UPDATE accounts
SET balance = balance - 2000.00
WHERE account_id = 101;

UPDATE accounts
SET balance = balance + 2000.00
WHERE account_id = 102;

INSERT INTO transfer_audit_log (from_account, to_account, amount, status)
VALUES (101, 102, 2000.00, 'COMMITTED');

COMMIT;

-- Verify post-COMMIT state (101 = 8000.00, 102 = 7000.00, Total = 15000.00)
SELECT * FROM accounts;
SELECT SUM(balance) AS total_bank_balance FROM accounts;


-- ----------------------------------------------------------------------------
-- 3. PART B: FORCED FAILURE WITH ROLLBACK (Consistency Preserved)
--    Debit 3,000.00 from 101, simulate a crash/constraint failure on credit,
--    then ROLLBACK so 101's 3,000.00 is restored completely.
-- ----------------------------------------------------------------------------
START TRANSACTION;

-- Step 1: Debit succeeds temporarily inside uncommitted transaction
UPDATE accounts
SET balance = balance - 3000.00
WHERE account_id = 101;

-- Mid-transaction check (uncommitted balance shows 5000.00)
SELECT * FROM accounts WHERE account_id = 101;

-- Step 2: Forced failure (e.g., invalid target account / CHECK constraint violation)
-- Attempting to force negative balance on account 102 triggers ERROR 3819:
UPDATE accounts
SET balance = -999.00
WHERE account_id = 102;

-- Step 3: Abort and roll back entire transaction
ROLLBACK;

-- Verify post-ROLLBACK state (101 is back to 8000.00, 102 = 7000.00, Total = 15000.00)
SELECT * FROM accounts;
SELECT SUM(balance) AS total_bank_balance FROM accounts;