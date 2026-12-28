# Assignment 8: Backend Testing and Code Quality

---

## Problem Statement
1. Write JUnit 5 unit tests for a grade calculator and student service.
2. Use parameterized tests for boundary marks: `0`, `49`, `50`, `74`, `75`, and `100`.
3. Use Mockito to mock a repository dependency and verify service behavior.
4. Write at least one integration / `MockMvc` test for a REST endpoint.
5. Generate a code coverage report (JaCoCo) and explain what it does and does not prove.
6. Run/perform a code-quality scan and classify findings by severity.

---

## Project Structure
```text
assignment8-backend-testing/
├── pom.xml                                                          # Spring Boot Test & JaCoCo configuration
├── README.md                                                        # Test strategy, coverage & quality summary
└── src/
    ├── main/java/com/hcltech/testingdemo/
    │   ├── TestingDemoApplication.java                              # Main Spring Boot entry point
    │   ├── model/Student.java                                       # Immutable Student record
    │   ├── repository/StudentRepository.java                        # Repository interface
    │   ├── service/
    │   │   ├── GradeCalculator.java                                 # Grade mapping logic
    │   │   └── StudentService.java                                  # Business logic & repository integration
    │   └── controller/
    │       └── StudentController.java                               # REST endpoint (/api/students/{id}/grade)
    └── test/java/com/hcltech/testingdemo/
        ├── service/
        │   ├── GradeCalculatorTest.java                             # Parameterized boundary & invalid input tests
        │   └── StudentServiceTest.java                              # Mockito unit tests with interaction verification
        └── controller/
            └── StudentControllerTest.java                           # @WebMvcTest MockMvc endpoint test
```

---

## Test Suite Overview
| Test Class | Tooling Used | What It Verifies |
| :--- | :--- | :--- |
| `GradeCalculatorTest` | JUnit 5 (`@ParameterizedTest`, `@CsvSource`, `@ValueSource`) | Exact boundary marks (`0`, `49`, `50`, `74`, `75`, `100`) and invalid mark exceptions (`-1.0`, `-0.01`, `100.01`, `150.0`). |
| `StudentServiceTest` | Mockito (`@Mock`, `@InjectMocks`, `verify`) | Service retrieval success, missing student exception handling, `verify(..., times(1))` and `never()` interactions. |
| `StudentControllerTest` | Spring `MockMvc` (`@WebMvcTest`, `@MockBean`) | HTTP `200 OK` status and JSON payload structure (`$.studentId`, `$.grade`) for `GET /api/students/{id}/grade`. |

---

## How to Run Tests & View Coverage Report

Execute the following commands in the VS Code PowerShell terminal:

```powershell
# Run all JUnit 5, Mockito, and MockMvc tests + generate JaCoCo report
mvn clean test

# Open the interactive JaCoCo HTML coverage report in your browser
Start-Process "target\site\jacoco\index.html"
```

### Sample Maven Surefire Output
```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.hcltech.testingdemo.controller.StudentControllerTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.hcltech.testingdemo.service.GradeCalculatorTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.hcltech.testingdemo.service.StudentServiceTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Results:
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

---

## Code Coverage Analysis (JaCoCo)

* **What Code Coverage Proves:** JaCoCo objectively measures which lines, instructions, and conditional branches were executed at least once during automated testing. It reliably highlights dead code and untested error paths.
* **What Code Coverage Does *Not* Prove:** High coverage does **not** guarantee software correctness or quality. It cannot detect missing assertions, misunderstood business requirements, weak boundary conditions, concurrency issues, or database/network failures in production.

---

## Code-Quality Findings & Severity Classification

| Severity | Finding | Location | Recommended Remediation |
| :--- | :--- | :--- | :--- |
| **High** | Missing global exception handler for REST errors | `StudentController.getGrade()` lets `IllegalArgumentException` propagate as HTTP `500` | Add `@RestControllerAdvice` to map not-found errors to `404 Not Found` |
| **Medium** | Deprecated `@MockBean` annotation on newer Spring Boot versions | `StudentControllerTest` | Plan migration to `@MockitoBean` when upgrading beyond Spring Boot 3.4+ |
| **Low** | Duplicated marks range validation (`0–100`) | Checked in both `GradeCalculator.calculateGrade()` and `StudentService.registerStudent()` | Centralize validation inside `GradeCalculator` or use Bean Validation on a DTO |

---

## Learning Reflection
* Learned how `@ParameterizedTest` eliminates duplicate boilerplate when testing boundary values across grade thresholds.
* Practiced isolating service logic with Mockito mocks and verifying side effects (`verify`, `times`, `never`), alongside testing web serialization using `MockMvc`.