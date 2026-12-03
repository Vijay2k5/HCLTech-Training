# Day 13: Functional Programming — Product Filter Engine

**Sprint:** Week 3 · Sprint 2 · Module 2  
**Git Commit:** `day-13: functional-programming`  
**Done When:** Zero anonymous inner classes remain where a lambda expression or method reference fits.

---

## Overview

This Maven project (`com.hcltech.fp`) implements a **Product Filter Engine** in Java 21 demonstrating built-in functional interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`), functional composition (`and`, `or`, `negate`, `andThen`), a custom `@FunctionalInterface` (`DiscountRule`), and all four kinds of method references.

---

## Key Concepts Covered

- **Built-in Functional Interfaces & Composition:**
  - `Predicate<Product>`: Composes stock status, category, and price ceiling filters via `.and(...)`.
  - `Function<Product, String>`: Builds a multi-stage pricing pipeline (`extractPrice -> applyDiscount -> addGst -> formatTag`) using `.andThen(...)`.
  - `Consumer<Product>`: Chains catalog display and final price quote printing via `.andThen(...)`.
  - `Supplier<Product>` / `Supplier<List<Product>>`: Lazily provides fallback default products and collection instances.
- **Custom `@FunctionalInterface`:** `DiscountRule` defines a single abstract `apply(double price)` method alongside a `default` `andThenRule(...)` combinator.
- **4 Kinds of Method References:**
  1. **Static method reference:** `FilterEngine::applyFestivalGst`
  2. **Bound instance method reference:** `tenPercentOff::apply` and `System.out::println`
  3. **Unbound instance method reference:** `Product::inStock`, `Product::price`, `Product::formatCatalogLine`
  4. **Constructor reference:** `ArrayList::new`

---

## Project Structure

```text
day13-functional-programming/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/fp/
                ├── Product.java
                ├── DiscountRule.java
                └── FilterEngine.java