# Day 10: JVM Memory Management Lab (`MemoryLab`)

**Sprint:** Week 2 · Sprint 1 · Module 1  
**Git Commit:** `day-10: memory-management`  
**Done When:** All 5 JVM memory experiments executed, recorded in a results table, and explained in your own words.

---

## Overview

This Maven project (`com.hcltech.memory`) provides a hands-on **Memory Lab** to observe how the HotSpot JVM allocates Stack frames versus Heap objects, triggers Minor/Major Garbage Collection, and behaves under common memory pitfalls (`StackOverflowError`, `OutOfMemoryError`, loop `String` concatenation, and `IntegerCache` reference equality).

---

## Key Concepts Covered

- **JVM Thread Stack vs. Shared Heap:**
  - Each thread owns a private **JVM Stack** storing method stack frames, local primitive variables, and object references.
  - All object instances and arrays live on the shared **Heap**, managed by Garbage Collection based on GC root reachability.
- **Generational Garbage Collection:**
  - Short-lived objects are allocated in **Young Generation (Eden)** and reclaimed quickly via **Minor GC** (`Pause Young`).
  - Long-lived reachable objects are promoted to **Old Generation (Tenured)**, triggering **Major/Full GC** when space runs low.
- **Common Memory Pitfalls:**
  - Unbounded recursion exhausting `-Xss` thread stack memory.
  - Retaining strong references in collections exhausting `-Xmx` heap space.
  - Quadratic $O(n^2)$ object churn from `String +=` inside loops instead of `StringBuilder`.
  - Autoboxed `Integer` reference comparison (`==`) failing outside the `-128` to `127` cache range.

---

## Project Structure

```text
memory-lab/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/memory/
                └── MemoryLab.java