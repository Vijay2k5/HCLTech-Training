# Day 17: Java 9–21 Features + Immutable Collections & Modern APIs

**Sprint:** Week 3 · Sprint 2 · Module 2  
**Git Commit:** `day-17: java-9-21-features`  
**Done When:** Records, sealed types, and exhaustive pattern-matching `switch` expressions are used meaningfully and run cleanly on Java 21.

---

## Overview

This Maven project (`com.hcltech.modernjava`) implements the **Shape & Invoice Lab (`ModernJavaLab`)** using modern Java 9–21 language and library features, including `sealed` interfaces, validated `record` types, exhaustive pattern-matching `switch` expressions, text blocks, unmodifiable collection factories (`List.of`, `Set.of`, `Map.of`), and modern `String` utilities.

---

## Key Concepts Covered

- **Records & Compact Constructors:** `Circle`, `Rectangle`, and `Triangle` model immutable geometry values with constructor-level positive-dimension validation.
- **Sealed Hierarchy:** `sealed interface Shape permits Circle, Rectangle, Triangle` restricts inheritance to known subtypes, allowing exhaustive `switch` expressions without a `default` branch.
- **Pattern Matching & Guarded `switch`:** Uses record deconstruction (`case Circle(double r)`) and `when` guards (`case Rectangle r when r.isSquare()`).
- **Text Blocks & Modern `String` API:** Formats multi-line invoice emails cleanly with `"""..."""` and sanitizes multi-line user input with `strip()`, `isBlank()`, `lines()`, and `repeat()`.
- **Immutable Collections:** Demonstrates structural immutability (`UnsupportedOperationException`) on `List.of()` and `Map.of()`.
