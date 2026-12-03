# Day 16: Concurrency Essentials — Async Price Aggregator

**Sprint:** Week 3 · Sprint 2 · Module 2  
**Git Commit:** `day-16: concurrency-essentials`  
**Done When:** Asynchronous execution is measurably faster than sequential calls, and a simulated supplier failure is handled gracefully without crashing.

---

## Overview

This Maven project (`com.hcltech.concurrency`) implements a **Price Aggregator** that queries 3 simulated slow vendor APIs (1.2 s – 1.8 s latency each) and compares sequential blocking calls, `ExecutorService` + `Callable` + `Future`, and non-blocking `CompletableFuture.allOf` pipelines with fault-tolerant recovery.

---

## Key Concepts Covered

- **Threads vs. Executors (`ExecutorService` + `Callable`):** Submits concurrent `Callable<SupplierQuote>` tasks to a fixed thread pool and retrieves results via `Future.get()`, reducing total wall-clock latency from the sum of delays (~4.4 s) to the slowest single call (~1.8 s).
- **Declarative Async Pipelines (`CompletableFuture`):**
  - `supplyAsync(..., ioPool)`: Runs I/O-bound supplier calls asynchronously on a dedicated executor.
  - `CompletableFuture.allOf(...)`: Coordinates completion of all 3 supplier futures without blocking intermediate steps.
  - `thenApply(...)` & `thenCombine(...)`: Transforms aggregated quotes to pick the best available price and combines quote + tax futures.
- **Fault Tolerance (`exceptionally`):** Recovers from a simulated `503 Service Unavailable` failure on `Vendor-Beta` by returning an unavailable fallback quote so the remaining healthy suppliers still produce a valid result.

---

## Project Structure

```text
day16-concurrency-essentials/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/concurrency/
                ├── SupplierQuote.java
                ├── SupplierClient.java
                └── PriceAggregator.java