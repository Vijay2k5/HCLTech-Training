# Day 22: SQL Transactions, ACID & Concurrency Control

---

## Overview

This folder (`day22-transactions`) implements the **Bank Transfer Lab** (`hcl_bank_lab`) in MySQL 8.0+ to demonstrate ACID transaction guarantees (`START TRANSACTION`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`) and pessimistic row-level locking (`SELECT ... FOR UPDATE`) across two concurrent database sessions.

---

## Key Concepts Covered

- **ACID Properties:**
  - **Atomicity:** Debit and credit updates execute as an indivisible unit (`COMMIT` applies both; `ROLLBACK` undoes partial writes on failure).
  - **Consistency:** Enforced via `CHECK (balance >= 0)` and preserved total bank liquidity (`SUM(balance)` stays invariant across transfers).
  - **Isolation:** Prevents concurrent transactions from corrupting shared state (addresses Dirty Reads, Non-Repeatable Reads, Phantom Reads, and Lost Updates).
  - **Durability:** Committed changes survive crashes via MySQL InnoDB redo logs.
- **Savepoints (`SAVEPOINT` / `ROLLBACK TO SAVEPOINT`):** Allows selective rollback of a failed sub-step without discarding earlier valid statements in the same transaction.
- **Preventing Lost Updates (`SELECT ... FOR UPDATE`):** Acquires an exclusive InnoDB row lock on the target account record so concurrent transactions serialize cleanly rather than overwriting each other's stale reads.

---

## Project Structure

```text
day22-transactions/
├── README.md
├── transactions.sql
├── session_lost_update.png       (Screenshot of Experiment 2A)
└── session_for_update_fix.png    (Screenshot of Experiment 2B)