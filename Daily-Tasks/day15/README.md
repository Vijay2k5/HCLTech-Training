# Day 15: Optional & Date/Time — Subscription Calculator

**Sprint:** Week 3 · Sprint 2 · Module 2  
**Git Commit:** `day-15: optional-date-time`  
**Done When:** Zero methods return `null`, and zero legacy `java.util.Date` or `java.util.Calendar` classes are used.

---

## Overview

This Maven project (`com.hcltech.datetime`) implements a **Subscription Calculator** using Java 21's `java.time` API and `Optional` best practices. It calculates subscription expiry dates, remaining days, grace-period windows, and `Asia/Kolkata` (IST) to `UTC` conversions while eliminating `null` return values from repository lookups.

---

## Key Concepts Covered

- **Null-Safe `Optional` Patterns:**
  - `SubscriptionRepository` returns `Optional<Subscription>` (`Optional.ofNullable` / `Optional.empty`) instead of `null`.
  - Uses `orElseThrow(() -> new SubscriptionNotFoundException(...))` for mandatory lookups.
  - Uses `flatMap`, `map`, and `orElseGet` for optional promo-code resolution without keeping `Optional` in record fields or method parameters.
- **Modern `java.time` API:**
  - `Period`: Models calendar-based billing cycles (`1 month`, `3 months`, `1 year`).
  - `LocalDate` & `ChronoUnit.DAYS`: Calculates expiry dates, grace-period deadlines, and exact days remaining.
  - `ZonedDateTime` & `ZoneId`: Converts timestamps accurately between `Asia/Kolkata` (IST) and `UTC` via `withZoneSameInstant(...)`.
  - `Duration` & `DateTimeFormatter`: Computes exact remaining days, hours, and minutes until expiry cutoff and formats human-readable timestamps.

---

## Project Structure

```text
day15-optional-datetime/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/datetime/
                ├── SubscriptionNotFoundException.java
                ├── SubscriptionPlan.java
                ├── Subscription.java
                ├── SubscriptionRepository.java
                └── SubscriptionCalculator.java