# Question 1: Student Performance Analytics and Management System

## Overview
A console-based Java application designed to manage student academic records, evaluate subject scores, and generate department-level performance analytics using **Modern Java (Java 17/21)** features.

## Tech Stack & Java Features Used
* **Java Version:** Java 17 or Java 21
* **Java Records:** Immutable data modeling for `Student` entities.
* **Immutable Collections:** `List.of()` and `List.copyOf()` to prevent unintended state mutation.
* **Streams API & Collectors:** `filter()`, `mapToDouble()`, `average()`, `max()`, `sorted()`, `Collectors.groupingBy()`, and `Collectors.summarizingDouble()`.
* **Functional Interfaces:** `Predicate<Student>`, `Comparator`, lambda expressions, and method references (`::`).
* **Null Safety:** `Optional<Student>` for safe record lookups.
* **Concurrency:** `CompletableFuture.supplyAsync()` for asynchronous performance report generation.

## Project Structure
```text
question1-student-analytics/
├── src/
│   └── StudentAnalyticsApp.java   # Main application & Student record definition
└── Q1_README.md                   # Project documentation
```

## Functional Requirements Checklist
- [x] `Student` model with ID, Name, Department, Semester, and 3 subject marks.
- [x] Minimum of 10 immutable student records initialized.
- [x] Display all student records formatted cleanly.
- [x] Filter students scoring `> 75%` using `Predicate` and Streams.
- [x] Calculate batch average percentage using `mapToDouble()` and `average()`.
- [x] Identify the overall topper with the highest total marks.
- [x] Group students by department using `Collectors.groupingBy()`.
- [x] Sort students in descending order of total marks using `Comparator`.
- [x] Handle missing student IDs safely using `Optional`.
- [x] Generate a department-wise performance report asynchronously via `CompletableFuture`.

## How to Compile and Run
1. Ensure JDK 17+ is installed (`java -version`).
2. Compile the source file:
   ```bash
   javac StudentAnalyticsApp.java
   ```
3. Run the application:
   ```bash
   java StudentAnalyticsApp
   ```