# Day 9: Generics & Try-With-Resources (`GenericToolkit`)

**Sprint:** Week 2 · Sprint 1 · Module 1  
**Git Commit:** `day-9: generics`  
**Done When:** `mvn clean compile` / `mvn clean package` succeeds with **zero raw types or unchecked warnings** (`-Xlint:unchecked`, `-Xlint:rawtypes`).

---

## Overview

This Maven project demonstrates Java 21 Generics and automatic resource management through a standalone **Generic Toolkit** (`com.hcltech.generics`). It covers type-safe parameterization, upper-bounded type parameters, PECS wildcards (`? extends` / `? super`), CSV file parsing with `try-with-resources`, and LIFO cleanup semantics with a custom `AutoCloseable` resource.

---

## Key Concepts Covered

- **Generic Classes & Type Erasure:** `Pair<K, V>` stores key-value pairs with compile-time type safety and proper `equals`/`hashCode` contracts.
- **Upper-Bounded Type Parameters:** `Box<T extends Number>` restricts instantiation to numeric wrappers (`Integer`, `Double`, `Long`, etc.) and exposes `doubleValue()`.
- **Bounded Generic Methods:** `<T extends Comparable<T>> T max(List<T> items)` finds the maximum element across any mutually comparable type.
- **PECS Wildcards (Producer Extends, Consumer Super):**
  - `sumNumbers(List<? extends Number>)` safely reads values from any `Number` subtype list.
  - `addDefaultIds(List<? super Integer>, int)` safely writes `Integer` values into `List<Integer>`, `List<Number>`, or `List<Object>`.
- **`try-with-resources` & `AutoCloseable`:**
  - Streams `src/main/resources/products.csv` via `BufferedReader` without leaking file descriptors.
  - `TrackedResource` logs `[OPEN]`, `[USE]`, and `[CLOSE]` to demonstrate reverse-order (LIFO) closing when multiple resources are declared.

---

## Project Structure

```text
generic-toolkit/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/hcltech/generics/
        │       ├── Pair.java
        │       ├── Box.java
        │       ├── GenericUtils.java
        │       ├── TrackedResource.java
        │       └── GenericToolkitApp.java
        └── resources/
            └── products.csv