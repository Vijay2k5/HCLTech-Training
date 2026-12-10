-- ============================================================================
-- Day 22: Transactions - Bank Transfer & Concurrency Lab (transactions.sql)
-- ============================================================================

DROP DATABASE IF EXISTS hcl_bank_lab;
CREATE DATABASE hcl_bank_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hcl_bank_lab;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    holder_name VARCHAR(80) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL CHECK (balance >= 0),
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE transfer_ledger (
    txn_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account INT NOT NULL,
    to_account INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    status ENUM('COMPLETED', 'ROLLED_BACK') NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ledger_from FOREIGN KEY (from_account) REFERENCES accounts(account_id),
    CONSTRAINT fk_ledger_to FOREIGN KEY (to_account) REFERENCES accounts(account_id)
);

INSERT INTO accounts (account_id, holder_name, balance) VALUES
(1001, 'Aarav Subramanian', 50000.00),
(1002, 'Divya Bharathi',    30000.00),
(1003, 'Karthik Narayanan', 10000.00);

-- Verify initial total bank liquidity = Rs. 90,000.00
SELECT SUM(balance) AS total_bank_balance FROM accounts;


-- ============================================================================
-- PART 1A: Successful Atomic Transfer with COMMIT (Atomicity & Consistency)
-- Transfer Rs. 5,000 from Account 1001 -> Account 1002
-- ============================================================================

START TRANSACTION;

UPDATE accounts
SET balance = balance - 5000.00
WHERE account_id = 1001;

UPDATE accounts
SET balance = balance + 5000.00
WHERE account_id = 1002;

INSERT INTO transfer_ledger (from_account, to_account, amount, status)
VALUES (1001, 1002, 5000.00, 'COMPLETED');

COMMIT;

-- Expected: 1001 = 45,000.00 | 1002 = 35,000.00 | Total still = 90,000.00
SELECT account_id, holder_name, balance FROM accounts;
SELECT * FROM transfer_ledger;


-- ============================================================================
-- PART 1B: Forced Failure Mid-Transfer with ROLLBACK
-- Attempt to transfer Rs. 25,000 from Account 1003 (only has Rs. 10,000) -> 1001
-- ============================================================================

START TRANSACTION;

-- Step 1: Credit destination account first
UPDATE accounts
SET balance = balance + 25000.00
WHERE account_id = 1001;

-- Step 2: Attempt debit on Account 1003 -> FAILS CHECK (balance >= 0) [Error 3819]
-- (Run with --force or step-by-step in Workbench to observe the error)
UPDATE accounts
SET balance = balance - 25000.00
WHERE account_id = 1003;

-- Step 3: Because Step 2 failed, undo Step 1 via ROLLBACK so money is not created out of thin air
ROLLBACK;

-- Expected: 1001 remains 45,000.00, 1003 remains 10,000.00, Total = 90,000.00
SELECT account_id, holder_name, balance FROM accounts;


-- ============================================================================
-- PART 1C: Partial Undo with SAVEPOINT
-- ============================================================================

START TRANSACTION;

UPDATE accounts SET balance = balance - 1000.00 WHERE account_id = 1001;
UPDATE accounts SET balance = balance + 1000.00 WHERE account_id = 1002;
SAVEPOINT sp_first_transfer;

-- Second transfer that we decide to cancel
UPDATE accounts SET balance = balance - 2000.00 WHERE account_id = 1001;
UPDATE accounts SET balance = balance + 2000.00 WHERE account_id = 1003;

-- Undo ONLY the second transfer back to savepoint, then commit the first transfer
ROLLBACK TO SAVEPOINT sp_first_transfer;
COMMIT;

-- Expected: 1001 = 44,000.00 | 1002 = 36,000.00 | 1003 = 10,000.00
SELECT account_id, holder_name, balance FROM accounts;


-- ============================================================================
-- PART 2: TWO-SESSION LAB (Run Interleaved in Session A & Session B Terminals)
-- ============================================================================
-- Reset Account 1001 to 50,000.00 before starting the two-session screenshots:
UPDATE accounts SET balance = 50000.00 WHERE account_id = 1001;

/*
-------------------------------------------------------------------------------
EXPERIMENT 2A: REPRODUCING A LOST UPDATE (Without Locking)
Goal: Both sessions read Rs. 50,000 and compute new balance in application logic.
      Session B's deposit overwrites Session A's withdrawal!
-------------------------------------------------------------------------------

[SESSION A]                                     [SESSION B]
---------------------------------------------   ---------------------------------------------
USE hcl_bank_lab;                               USE hcl_bank_lab;
START TRANSACTION;                              START TRANSACTION;
SELECT balance FROM accounts                    SELECT balance FROM accounts
WHERE account_id = 1001;                        WHERE account_id = 1001;
-- Reads 50000.00                               -- Also reads 50000.00!

-- Session A withdraws Rs. 5,000 (50000 - 5000 = 45000):
UPDATE accounts SET balance = 45000.00
WHERE account_id = 1001;
COMMIT;
                                                -- Session B deposits Rs. 10,000 using its
                                                -- stale read (50000 + 10000 = 60000):
                                                UPDATE accounts SET balance = 60000.00
                                                WHERE account_id = 1001;
                                                COMMIT;

-- CHECK FINAL BALANCE IN EITHER SESSION:
SELECT account_id, balance FROM accounts WHERE account_id = 1001;
-- RESULT: 60,000.00 (Session A's Rs. 5,000 withdrawal was LOST! Should be 55,000.00)

-------------------------------------------------------------------------------
EXPERIMENT 2B: FIXING LOST UPDATE WITH SELECT ... FOR UPDATE (Pessimistic Lock)
Reset balance first: UPDATE accounts SET balance = 50000.00 WHERE account_id = 1001;
-------------------------------------------------------------------------------

[SESSION A]                                     [SESSION B]
---------------------------------------------   ---------------------------------------------
START TRANSACTION;                              START TRANSACTION;
SELECT balance FROM accounts                    SELECT balance FROM accounts
WHERE account_id = 1001 FOR UPDATE;             WHERE account_id = 1001 FOR UPDATE;
-- Acquires exclusive row lock (reads 50000)    -- BLOCKS & WAITS until Session A commits!

UPDATE accounts SET balance = 45000.00
WHERE account_id = 1001;
COMMIT;
-- Lock released!                               -- Session B unblocks NOW and reads 45000.00!
                                                -- Computes 45000 + 10000 = 55000.00:
                                                UPDATE accounts SET balance = 55000.00
                                                WHERE account_id = 1001;
                                                COMMIT;

-- CHECK FINAL BALANCE IN EITHER SESSION:
SELECT account_id, balance FROM accounts WHERE account_id = 1001;
-- RESULT: 55,000.00 (Both transactions preserved accurately!)
*/