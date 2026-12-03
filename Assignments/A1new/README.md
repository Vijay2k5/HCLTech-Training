# Assignment 1: Student Collection & Functional Interfaces

## Student & Assignment Details
* **Programme:** HCLTech Student Training Programme (Full-Stack Development)
* **Module:** Modern Java — Collections & Functional Interfaces
* **Assignment:** Part A – Assignment 1
* **Java Version:** Java 17 / Java 21 LTS

---

## Problem Statement
Create a `Student` class or `record` containing student ID, name, and marks, and store at least ten students in a collection. Use `Predicate` to filter students who scored 50 or above, `Function` to convert each qualifying student into a formatted display string, and `Consumer` to print the results.

---

## Project Structure
```text
assignment-1-functional-interfaces/
├── StudentFunctionalDemo.java   # Source code implementing Student record & functional interfaces
└── README.md                    # Project documentation, approach, and execution evidence
```

---

## Implementation Approach

1. **Immutable Data Modeling (`Student` Record):**
   * Defined `public record Student(int id, String name, double marks)` to encapsulate student attributes immutably with built-in `equals()`, `hashCode()`, and `toString()`.
   * Included a compact constructor to enforce domain validation (`0.0 <= marks <= 100.0`), rejecting invalid scores with an `IllegalArgumentException`.
   * Stored 10 student records in an unmodifiable `List.of(...)` collection covering normal scores (`64.0`–`92.5`), exact pass/fail boundaries (`50.0` and `49.9`), and extreme bounds (`0.0` and `100.0`).

2. **Functional Interfaces (`java.util.function`):**
   * **`Predicate<Student>` (`scored50OrAbove`):** Encapsulates the boolean filtering criterion (`student -> student.marks() >= 50.0`), keeping eligibility logic modular and reusable.
   * **`Function<Student, String>` (`toDisplayString`):** Transforms each `Student` object into a cleanly aligned display string showing ID, name, marks, and pass status.
   * **`Consumer<String>` (`printResult`):** Handles terminal output via method reference (`System.out::println`), decoupling presentation from data transformation.

---

## How to Compile and Run

### Prerequisites
* JDK 17 or JDK 21 installed (`java -version`)

### Commands (VS Code PowerShell)
```powershell
# Compile the source file
javac StudentFunctionalDemo.java

# Run the program
java StudentFunctionalDemo
```

---

## Sample Output & Test Evidence
```text
=== STUDENTS SCORING 50 OR ABOVE ===
ID: 101  | Name: Aarav Sharma     | Marks:  92.5 | Status: PASS
ID: 102  | Name: Diya Nair        | Marks:  78.0 | Status: PASS
ID: 103  | Name: Karthik Raja     | Marks:  50.0 | Status: PASS
ID: 105  | Name: Rohan Verma      | Marks:  85.0 | Status: PASS
ID: 106  | Name: Sneha Pillai     | Marks:  64.0 | Status: PASS
ID: 108  | Name: Ananya Menon     | Marks: 100.0 | Status: PASS
ID: 110  | Name: Kavya Krishnan   | Marks:  71.5 | Status: PASS

=== INVALID INPUT BOUNDARY TEST ===
Validation caught: Invalid marks (-5.0) for student: Invalid Record
```

---

## Test Cases Covered
* **Normal Cases:** Passing students (`64.0`–`92.5`) are included; failing students (`33.0`) are excluded.
* **Boundary Cases:** Exact passing threshold (`50.0`) passes; `49.9` is excluded; `0.0` and `100.0` are accepted as valid mark limits.
* **Invalid Input Case:** Negative marks (`-5.0`) trigger `IllegalArgumentException` in the compact constructor.

---

## Learning Reflection
* Learned how `Predicate`, `Function`, and `Consumer` separate filtering, transformation, and side-effect output into composable building blocks.
* Practiced using Java `record` compact constructors to guarantee data integrity at object creation time.