# Day 11: AI Integration (Core Java) — Prompt & Review Drill

**Sprint:** Week 2 · Sprint 1 · Module 1  
**Git Commit:** `day-11: ai-integration-core-java`  
**Done When:** ≥ 5 genuine AI-generated defects identified, documented, and fixed with zero unchecked warnings.

---

## Overview

This Maven project (`com.hcltech.aidrill`) practices structured prompt engineering and critical code auditing on AI-generated Core Java classes (`Student` and `StudentService`). It contrasts vague vs. specific prompting and applies a systematic 6-point OOP review checklist (encapsulation, defensive collection copies, `equals`/`hashCode` contracts, null safety, collection selection, and exception handling).

---

## Key Concepts Covered

- **Specific vs. Vague Prompts:** Constraining field visibility, validation rules, defensive return types, and business-key equality directly in the prompt to reduce boilerplate defects.
- **6-Point AI Code Review Checklist:**
  1. **Collection Selection:** Replacing linear $O(n)$ `ArrayList` scans with `Map<String, Student>` (`LinkedHashMap`) for $O(1)$ ID lookups and duplicate prevention.
  2. **Encapsulation & Defensive Copies:** Wrapping internal lists in `Collections.unmodifiableList(...)` and copying input collections in constructors.
  3. **`equals` & `hashCode` Contract:** Restricting equality strictly to immutable business keys (`rollNumber`) instead of mutable fields (`gpa`, `enrolledCourses`).
  4. **Null Safety:** Returning `Optional<Student>` instead of `null` and validating parameters with `Objects.requireNonNull()`.
  5. **Exception Propagation:** Replacing empty/swallowed `catch (Exception e)` blocks with explicit domain exceptions (`IllegalArgumentException` / `IllegalStateException`).
  6. **Boundary & In-Place Mutation Guards:** Cloning internal collections before sorting and clamping pagination limits with `Math.min(limit, copy.size())`.

---

## Project Structure

```text
ai-review-drill/
├── pom.xml
├── README.md
├── AI_REVIEW_REPORT.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/aidrill/
                ├── Student.java
                ├── StudentService.java
                └── DrillApp.java