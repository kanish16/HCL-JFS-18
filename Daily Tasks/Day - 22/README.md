# Day 22 — Bank Transfer Lab (Transactions, Rollback & Row-Level Locking)

- **Deliverables:** `transactions.sql` + two-session screenshots (`commit-rollback.png`, `lost-update.png`, `for-update-fix.png`)
- **Git Commit:** `day-22: transactions`

## Overview
Implemented a bank fund-transfer lab (`bank_transfer_lab`) in MySQL 8.0 to demonstrate ACID transaction guarantees (`COMMIT` and `ROLLBACK`), reproduce a concurrent **Lost Update** anomaly across two active database sessions, and eliminate it using pessimistic row-level locking (`SELECT ... FOR UPDATE`).

---

## 1. Atomic Fund Transfers (`COMMIT` vs. `ROLLBACK`)

| Scenario                | Operations Executed                                                                                                         | Account `101` (Aarav) | Account `102` (Meera) | Total Bank Balance | Outcome                                      |
|:------------------------|:----------------------------------------------------------------------------------------------------------------------------|:---------------------:|:---------------------:|:------------------:|:---------------------------------------------|
| **Initial State**       | Seeded two accounts                                                                                                         |      `10,000.00`      |      `5,000.00`       |  **`15,000.00`**   | Baseline consistency                         |
| **Part A (`COMMIT`)**   | Debited `2,000.00` from `101`, credited `2,000.00` to `102`, logged audit record                                            |      `8,000.00`       |      `7,000.00`       |  **`15,000.00`**   | Both updates persisted atomically            |
| **Part B (`ROLLBACK`)** | Debited `3,000.00` from `101` (`5,000.00` uncommitted), forced `CHECK` failure (`ERROR 3819`) on `102`, executed `ROLLBACK` |      `8,000.00`       |      `7,000.00`       |  **`15,000.00`**   | Partial debit reverted; data left consistent |

---

## 2. Two-Session Concurrency Experiments (Account `101` Starting at `8,000.00`)

### Experiment 1: Lost Update Anomaly (Unprotected Reads)
1. **Session A** and **Session B** both started transactions and read the same initial balance (`8,000.00`).
2. **Session A** deposited `+1,000.00` (`8000.00 + 1000.00 = 9000.00`) and committed.
3. **Session B** calculated its withdrawal from its stale read (`8000.00 - 2000.00 = 6000.00`) and committed—overwriting Session A's deposit (`6,000.00` instead of the expected `7,000.00`).

### Experiment 2: Fixing Lost Update with `SELECT ... FOR UPDATE`
1. **Session A** started a transaction and acquired an exclusive row lock (`SELECT balance FROM accounts WHERE account_id = 101 FOR UPDATE`).
2. **Session B** executed `SELECT ... FOR UPDATE` on row `101` and **blocked** until Session A completed its `+1,000.00` deposit and committed (`9,000.00`).
3. Once Session A released the lock, **Session B** unblocked, read the fresh `9,000.00`, deducted `2,000.00`, and committed—producing the exact consistent balance of **`7,000.00`**.

---

## How to Run
```powershell
Get-Content "Daily Tasks\Day - 22\transactions.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --force