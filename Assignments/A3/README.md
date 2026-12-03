# Assignment 2: Modern Java (8–21) — Streams, Optional, Text Blocks & Switch Expressions

## Student & Assignment Details

- **Programme:** HCLTech Student Training Programme (Full-Stack Development)
- **Module:** Modern Java (Java 8–21)
- **Assignment:** Part A – Assignment 2
- **Java Version:** Java 17 / Java 21 LTS

---

## Problem Statement

Build a Modern Java application that:

1. Uses a Stream pipeline to calculate the number of passed students, highest mark, and average mark.
2. Uses `Optional` to safely handle a student search that may return no result.
3. Creates a text-block (`"""`) based performance report and uses a `switch` expression to map numeric marks to letter grades.

---

## Project Structure

```text
assignment-2-modern-java/
├── ModernJavaStudentReport.java   # Source code implementing Streams, Optional, switch & text blocks
└── README.md                      # Documentation, functional explanation, and sample output
```

---

## Functional Interfaces & Stream Operations Explanation

1. **Stream Pipeline & Summary Statistics:**
   - Instead of manual loops and mutable counter variables, declarative Stream operations process the student collection cleanly:
     - `.filter(s -> s.marks() >= 50.0).count()` counts students meeting the pass threshold.
     - `.mapToDouble(Student::marks).summaryStatistics()` computes both the maximum score (`getMax()`) and class average (`getAverage()`) in a single primitive `DoubleStream` pass without auto-boxing overhead.

2. **Null-Safe Lookups with `Optional<Student>`:**
   - `findStudentById(List<Student>, int)` filters the stream by ID and terminates with `.findFirst()`, returning an `Optional<Student>`.
   - Calling code avoids raw `null` checks and `NullPointerException` risks by chaining `.map(...).orElse(...)` to cleanly handle both existing records (`101`) and missing IDs (`999`).

3. **Exhaustive `switch` Expressions (Java 14+):**
   - `mapMarksToGrade(double)` converts marks into ten-point integer brackets (`(int) marks / 10`) and maps them to letter grades (`A+`, `A`, `B`, `C`, `D`, `F`) using arrow-case syntax (`case 10, 9 -> "A+"`).
   - Unlike traditional `switch` statements, switch expressions return a value directly, eliminate fall-through bugs, and enforce exhaustiveness via `default`.

4. **Multi-Line Text Blocks (Java 15+):**
   - The summary banner is constructed using a `"""` text block combined with `.formatted(...)`, preserving clean layout and readability without escaped `\n` characters or string concatenation.

---

## How to Compile and Run

### Prerequisites

- JDK 17 or JDK 21 installed (`java -version`)

### Commands (VS Code PowerShell)

```powershell
# Compile the source file
javac ModernJavaStudentReport.java

# Run the program
java ModernJavaStudentReport
```

---

## Sample Output & Test Evidence

```text
=============================================
         STUDENT PERFORMANCE SUMMARY
=============================================
Total Students Evaluated : 10
Passed Students (>= 50)  : 7
Highest Mark             : 100.00
Average Mark             : 66.35
=============================================

=== GRADE BREAKDOWN ===
ID: 101 | Aarav Sharma     | Marks:  92.5 | Grade: A+
ID: 102 | Diya Nair        | Marks:  78.0 | Grade: B
ID: 103 | Karthik Raja     | Marks:  50.0 | Grade: D
ID: 104 | Meera Iyer       | Marks:  49.9 | Grade: F
ID: 105 | Rohan Verma      | Marks:  85.0 | Grade: A
ID: 106 | Sneha Pillai     | Marks:  64.0 | Grade: C
ID: 107 | Vikram Das       | Marks:  33.0 | Grade: F
ID: 108 | Ananya Menon     | Marks: 100.0 | Grade: A+
ID: 109 | Pranav Kulkarni  | Marks:   0.0 | Grade: F
ID: 110 | Kavya Krishnan   | Marks:  71.5 | Grade: B

=== OPTIONAL STUDENT SEARCH ===
Match Found -> Aarav Sharma (Marks: 92.5, Grade: A+)
No student found with ID: 999
```

---

## Learning Reflection

- Understood how primitive streams (`DoubleStream` via `mapToDouble`) efficiently compute aggregate metrics in one pass.
- Reinforced defensive programming with `Optional` for absent lookup results and saw how modern Java features (`switch` expressions and text blocks) improve code clarity and maintainability.

- I worked in a local repository and did not create new GitHub repository.

- The folder "student-record-app" is used the local repository.

- The working and merge conflict has been recorded as Screenshots.
