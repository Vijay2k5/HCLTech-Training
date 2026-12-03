# Day 14: Streams API — Sales Analytics Engine

**Sprint:** Week 3 · Sprint 2 · Module 2  
**Git Commit:** `day-14: streams-api`  
**Done When:** Every analytical report uses `Collectors` with zero external mutation inside stream pipelines.

---

## Overview

This Maven project (`com.hcltech.streams`) processes **1,000 simulated e-commerce orders** using declarative Java 21 Stream pipelines and the `Collectors` API. It also benchmarks sequential streams against `parallelStream()` on a stateless, CPU-intensive transformation.

---

## Key Concepts Covered

- **Intermediate & Terminal Operations:** `stream()`, `flatMap()`, `map()`, `distinct()`, `sorted()`, `limit()`, `collect()`, and `toList()`.
- **Collectors API:**
  - `Collectors.groupingBy(..., Collectors.summingDouble(...))` for category-wise revenue aggregation and customer spend ranking.
  - `Collectors.partitioningBy(..., Collectors.counting())` to split `DELIVERED` vs. non-delivered orders.
  - `Collectors.summarizingDouble(...)` and `Collectors.averagingInt(...)` for basket value and item-count statistics.
  - `Collectors.joining(", ")` to produce a sorted, deduplicated catalog string.
- **Stateless Purity:** No shared lists, maps, or counters are mutated inside `forEach` or intermediate steps.
- **Sequential vs. Parallel Streams:** Demonstrates JIT warm-up and timing comparison for CPU-bound mathematical scoring across 1,000 orders.

---

## Project Structure

```text
day14-streams-api/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/streams/
                ├── OrderItem.java
                ├── Order.java
                └── SalesAnalytics.java