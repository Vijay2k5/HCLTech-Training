# AI Code Review Note (Assessment 1)

## Snippet Generated via Copilot
```java
public List<String> getAssignedItemIds() {
    return assignedItemIds; // Flaw: leaks mutable internal list
}# Day 12: Assessment 1 — Core Java Checkpoint

**Sprint:** Week 2 · Sprint 1 · Module 1  
**Git Commit:** `day-12: assessment-1`  
**Done When:** Plain Java + Maven console application implements 2 end-to-end domain flows in memory and satisfies all 9 criteria of the 100-mark A1 rubric.

---

## Overview

This Maven project (`com.hcltech.a1`) is a standalone Core Java 21 console application built without Spring or external databases. It implements master-data registration and resource allocation/release flows in memory while demonstrating OOP design, polymorphism, custom checked/unchecked exceptions, deliberate usage of `List`, `Set`, `Map`, and `Queue`, custom generics, and clean Maven/Git hygiene.

---

## Rubric Architecture Mapping

| Criterion | Marks | Implementation in Project |
| :--- | :-: | :--- |
| **1. OOP Design** | 15 | Encapsulated domain models (`BaseEntity`, `Item`, `AccountHolder`) across dedicated packages with constructor validation and defensive copies |
| **2. Inheritance & Polymorphism** | 15 | Abstract `BaseEntity<ID>` hierarchy + `FeePolicy` interface implemented by `StandardFeePolicy` with `@Override` and overloaded methods |
| **3. Exception Handling** | 15 | Custom checked `DomainRuleException` + custom unchecked `ValidationException` + `try-with-resources` `Scanner` |
| **4. Collections Framework** | 15 | `Map` ($O(1)$ ID store), `Set` (unique categories), `Queue` (`ArrayDeque` FIFO waitlist), `List` (audit log) + `Comparable`/`Comparator` |
| **5. Generics** | 10 | `CrudRepository<T extends BaseEntity<ID>, ID>` and `InMemoryRepository` with PECS wildcard `Predicate<? super T>` |
| **6. Fundamentals & Correctness** | 10 | Crash-proof `do-while` + `switch` console menu handling normal and edge cases cleanly |
| **7. Code Quality & Memory** | 10 | Centralized `AppConstants` (zero magic numbers), small cohesive methods, stack/heap separation |
| **8. Git & Maven Hygiene** | 5 | Clean `pom.xml` (`-Xlint:unchecked`, `-Xlint:rawtypes`), `.gitignore`, feature branch commits |
| **9. AI Review** | 5 | Documented Copilot snippet and defensive-list fix in `AI_REVIEW.md` |

---

## Project Structure

```text
a1-core-java/
├── pom.xml
├── .gitignore
├── README.md
├── AI_REVIEW.md
└── src/
    └── main/
        └── java/
            └── com/hcltech/a1/
                ├── AppConstants.java
                ├── MainApp.java
                ├── exception/
                │   ├── DomainRuleException.java
                │   └── ValidationException.java
                ├── model/
                │   ├── BaseEntity.java
                │   ├── Item.java
                │   └── AccountHolder.java
                ├── policy/
                │   ├── FeePolicy.java
                │   └── StandardFeePolicy.java
                ├── repository/
                │   ├── CrudRepository.java
                │   └── InMemoryRepository.java
                └── service/
                    └── CoreService.java