# Assignment 1: Modern Java (8–21) — Student Record Manager

## Student & Assignment Details
* **Programme:** HCLTech Student Training Programme (Full-Stack Development)
* **Module:** Modern Java (Java 8–21)
* **Assignment:** Part A – Assignment 1
* **Java Version:** Java 17 / Java 21 LTS

---

## Problem Statement
Develop a Modern Java console application that manages student records using immutable `record` types, functional interfaces (`Predicate`, `Function`, `Consumer`), Java Streams, `Optional` for null-safe lookups, `switch` expressions for grade calculation, and multi-line text blocks for formatted reporting.

---

## Project Structure
```text
assignment-1-modern-java/
├── StudentRecordManager.java   # Main source code implementing all 5 tasks
└── README.md                   # Documentation, approach, and execution evidence
```

---

## Features & Implementation Approach

1. **Immutable Data Modeling (`record`):**
   * Defined `public record Student(int id, String name, double marks)` to eliminate boilerplate getters, `equals()`, `hashCode()`, and `toString()`.
   * Added a compact constructor to validate that marks strictly fall within `[0.0, 100.0]`, throwing an `IllegalArgumentException` for out-of-range inputs.
   * Initialized a collection of 10 student records covering normal scores (`64.0`–`92.5`), boundary pass/fail scores (`50.0` and `49.5`), and minimum/maximum bounds (`0.0` and `100.0`).

2. **Functional Interfaces (`Predicate`, `Function`, `Consumer`):**
   * `Predicate<Student>`: Encapsulated the pass criterion (`s -> s.marks() >= 50.0`) for reusable filtering.
   * `Function<Student, String>`: Transformed each `Student` record into a formatted display string alongside its letter grade.
   * `Consumer<String>`: Separated console output (`System.out::println`) from stream processing logic.

3. **Stream API Aggregations:**
   * Calculated the total count of passed students using `.filter(isPassed).count()`.
   * Computed the highest mark and class average in a single pass using `.mapToDouble(Student::marks).summaryStatistics()`.

4. **Null-Safe Student Search (`Optional`):**
   * Implemented `findStudentById(List<Student>, int)` returning `Optional<Student>` via `.findFirst()`.
   * Handled both existing IDs (`105`) and missing IDs (`999`) gracefully using `.map(...).orElse(...)` without risking `NullPointerException`.

5. **Modern Switch Expressions & Text Blocks:**
   * Mapped score brackets (`(int) marks / 10`) to letter grades (`A+`, `A`, `B`, `C`, `D`, `F`) using a concise, exhaustive `switch` expression.
   * Formatted the class performance summary banner using a Java `"""` text block and `.formatted()`.

---

## How to Compile and Run

### Prerequisites
* JDK 17 or JDK 21 installed (`java -version`)

### Commands
```bash
# Compile the source file
javac StudentRecordManager.java

# Run the application
java StudentRecordManager
```

---

## Sample Output & Test Evidence
```text
=== PASSED STUDENTS (Marks >= 50) ===
ID: 101 | Aarav Sharma     | Marks:  92.5 | Grade: A+
ID: 102 | Diya Nair        | Marks:  78.0 | Grade: B
ID: 103 | Karthik Raja     | Marks:  50.0 | Grade: D
ID: 105 | Rohan Verma      | Marks:  85.0 | Grade: A
ID: 106 | Sneha Pillai     | Marks:  64.0 | Grade: C
ID: 108 | Ananya Menon     | Marks: 100.0 | Grade: A+
ID: 110 | Kavya Krishnan   | Marks:  71.5 | Grade: B

=========================================
       CLASS PERFORMANCE REPORT
=========================================
Total Students   : 10
Passed Students  : 7
Highest Mark     : 100.00
Average Mark     : 66.35
=========================================

=== STUDENT SEARCH TESTS ===
Found -> Rohan Verma (Marks: 85.0, Grade: A)
Student with ID 999 not found.

=== INVALID INPUT TEST ===
Caught expected validation error: Invalid marks for Test Invalid: 105.0
```

---

## Test Cases Covered
* **Normal Cases:** Standard passing and failing marks (`64.0`–`92.5`, `33.0`) and valid ID lookup (`105`).
* **Boundary Cases:** Exact pass threshold (`50.0`), just below pass threshold (`49.5`), minimum score (`0.0`), and maximum score (`100.0`).
* **Invalid / Edge Cases:** Non-existent student ID search (`999`) handled via `Optional`, and invalid mark entry (`105.0`) rejected by compact constructor validation.

---

## Learning Reflection
* Gained hands-on proficiency in replacing imperative `for` loops and null checks with declarative Stream pipelines and `Optional`.
* Understood how Java `record` types enforce immutability and clean domain modeling while `switch` expressions and text blocks reduce verbosity and formatting bugs.