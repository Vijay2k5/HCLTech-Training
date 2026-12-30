# Assignment 10: SOLID and Design Patterns

---

## Problem Statement
1. Inspect a class that performs validation, database access, and email sending. Identify its **Single Responsibility Principle (SRP)** violation and refactor it.
2. Implement a **Strategy** interface with at least two interchangeable algorithms.
3. Use **constructor injection** so a service depends on abstractions rather than concrete implementations.
4. Identify one appropriate use case each for **Factory**, **Adapter**, **Repository**, and **Builder** patterns.
5. Explain why introducing a pattern without a real design need can make code harder to maintain.

---

## Class Diagrams (Before & After Refactoring)

### Before: SRP Violation (`StudentManagerBad`)
```text
+-----------------------------------+
|      StudentManagerBad (BAD)      |
+-----------------------------------+
| + registerStudent(name, marks)    |
|   - validates input               |
|   - saves to database             |
|   - sends welcome email           |
+-----------------------------------+
(Multiple separate reasons to change!)
```

### After: SRP + Strategy + Constructor Injection
```text
                         +-------------------------------+
                         |   StudentRegistrationService  |
                         +-------------------------------+
                         | - validator: StudentValidator |
                         | - repository: StudentRepo     |
                         | - notifier: NotificationSvc   |
                         | - grading: GradingStrategy    |
                         +---------------+---------------+
                                         | (constructor injection)
        +----------------+---------------+---------------+----------------+
        v                v                               v                v
+---------------+ +--------------+               +---------------+ +------------------+
|StudentValidator| |StudentRepo  |               |NotificationSvc| | <<interface>>    |
+---------------+ +--------------+               +---------------+ | GradingStrategy  |
| + validate()  | | + save()     |               | + sendWelcome | +--------+---------+
+---------------+ +--------------+               +---------------+          ^
                                                                            |
                                                          +-----------------+-----------------+
                                                          |                                   |
                                                +---------+---------+               +---------+---------+
                                                | StandardGrading   |               | HonorsGrading     |
                                                +-------------------+               +-------------------+
```

---

## Project Structure
```text
assignment10-solid-patterns/
├── README.md                                  # Class diagrams, design rationale & pattern notes
└── src/
    ├── before/
    │   └── StudentManagerBad.java             # Original class violating SRP
    └── after/
        ├── Student.java                       # Immutable Student record
        ├── StudentValidator.java              # Single-responsibility validation class
        ├── StudentRepository.java             # Repository abstraction (interface)
        ├── InMemoryStudentRepository.java     # Concrete in-memory repository
        ├── NotificationService.java           # Notification abstraction (interface)
        ├── ConsoleEmailNotifier.java          # Concrete console email notifier
        ├── GradingStrategy.java               # Strategy interface
        ├── StandardGradingStrategy.java       # Interchangeable algorithm 1 (PASS / FAIL)
        ├── HonorsGradingStrategy.java         # Interchangeable algorithm 2 (DISTINCTION / FIRST CLASS / ...)
        ├── StudentRegistrationService.java    # Orchestrator using constructor injection
        └── SolidDemoApp.java                  # Main entry point demonstrating both strategies
```

---

## How to Compile and Run (VS Code PowerShell)
```powershell
javac -d out src\before\*.java src\after\*.java
java -cp out after.SolidDemoApp
```

### Sample Output
```text
=== Strategy 1: Standard Grading ===
[REPOSITORY] Saved student: Aarav Sharma (marks=78.0)
[EMAIL] Welcome Aarav Sharma! Your calculated grade is: PASS

=== Strategy 2: Honors Grading ===
[REPOSITORY] Saved student: Diya Nair (marks=88.5)
[EMAIL] Welcome Diya Nair! Your calculated grade is: DISTINCTION
```

---

## Design Rationale

### 1. SRP Violation & Refactoring
In `StudentManagerBad`, validation rules, database persistence, and email notification formatting are tightly coupled inside one method. Changing the email provider, database schema, or validation constraints forces modifications to the same class, increasing regression risk. Refactoring splits each concern into its own focused class (`StudentValidator`, `StudentRepository`, `NotificationService`).

### 2. Strategy Pattern & Constructor Injection
`StudentRegistrationService` accepts `StudentRepository`, `NotificationService`, and `GradingStrategy` via its constructor. Depending on abstractions rather than concrete classes (Dependency Inversion Principle) lets callers swap `StandardGradingStrategy` and `HonorsGradingStrategy` at runtime—or inject Mockito mocks during unit testing—without modifying the service.

### 3. Appropriate Use Cases for Key Design Patterns
| Pattern | Appropriate Use Case in a Student Course Management Portal |
| :--- | :--- |
| **Factory** | Creating different `ReportExporter` instances (`PdfReportExporter`, `CsvReportExporter`, `ExcelReportExporter`) based on a requested export format string. |
| **Adapter** | Wrapping a legacy university SMS/email SDK with an incompatible method signature so it conforms to your application's `NotificationService` interface. |
| **Repository** | Abstracting SQL/JPA queries behind `StudentRepository` so services fetch and save `Student` objects without coupling to database tables or SQL dialects. |
| **Builder** | Constructing complex `CourseEnrollmentReport` or `StudentProfile` objects that have many optional fields (scholarship status, advisor, electives, honors flag) cleanly without telescoping constructors. |

### 4. Why Unnecessary Design Patterns Hurt Maintainability
Introducing a design pattern without a real, recurring problem adds **unnecessary abstraction layers, extra interfaces, and indirection**. Developers have to jump across multiple wrapper classes just to trace simple business logic, onboarding takes longer, and debugging becomes harder. Prefer simple, readable code first and refactor toward a pattern only when variation, coupling, or duplication genuinely warrants it.

---

## Learning Reflection
* Practiced identifying multiple reasons to change inside a single class and refactoring them into cohesive, single-responsibility collaborators.
* Experienced how constructor injection combined with the Strategy pattern makes business logic extensible and easy to unit-test.