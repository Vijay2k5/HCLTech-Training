# Assignment 6: Spring Core, Spring Boot, and REST — Student Management API

## Student & Assignment Details
* **Programme:** HCLTech Student Training Programme (Full-Stack Development)
* **Module:** Spring Core, Spring Boot, and RESTful Web Services
* **Assignment:** Part A – Assignment 6
* **Tech Stack:** Java 17/21, Spring Boot 3.3.5, Spring Data JPA, H2 Database, Jakarta Bean Validation, SpringDoc OpenAPI 2.6

---

## Problem Statement
1. Develop a Spring Boot REST service for managing student records.
2. Separate responsibilities across `controller`, `service`, `repository`, `entity`, and `dto` layers.
3. Implement `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` HTTP operations.
4. Validate incoming request payloads using Bean Validation (`@Valid`) and Jakarta constraints.
5. Implement centralized exception handling using `@RestControllerAdvice` (`@ControllerAdvice`).
6. Document all API endpoints and request/response schemas using OpenAPI (Swagger UI).

---

## Project Architecture & Package Structure
```text
assignment6-student-rest/
├── pom.xml                                                          # Maven dependencies (Web, JPA, Validation, H2, OpenAPI)
├── README.md                                                        # Project documentation, API reference, and architecture notes
└── src/
    └── main/
        ├── java/com/hcltech/studentapi/
        │   ├── StudentApiApplication.java                           # Spring Boot entry point & OpenAPI metadata
        │   ├── controller/
        │   │   └── StudentController.java                           # REST endpoints (GET, POST, PUT, PATCH, DELETE)
        │   ├── service/
        │   │   └── StudentService.java                              # Business logic, duplicate checks, DTO mapping
        │   ├── repository/
        │   │   └── StudentRepository.java                           # Spring Data JPA persistence interface
        │   ├── entity/
        │   │   └── Student.java                                     # JPA database entity
        │   ├── dto/
        │   │   ├── StudentRequestDTO.java                           # Input DTO with validation rules (POST / PUT)
        │   │   ├── StudentPatchDTO.java                             # Partial update DTO (PATCH)
        │   │   └── StudentResponseDTO.java                          # Output DTO including computed letter grade
        │   └── exception/
        │       ├── ResourceNotFoundException.java                   # Custom 404 exception
        │       ├── DuplicateEmailException.java                     # Custom 409 exception
        │       └── GlobalExceptionHandler.java                      # Centralized @RestControllerAdvice error handler
        └── resources/
            └── application.properties                               # Server port, H2 datasource, and Swagger UI config
```

---

## Layered Architecture Explanation
* **Controller Layer (`StudentController`):** Exposes versioned REST endpoints under `/api/v1/students`, maps HTTP verbs and status codes (`200 OK`, `201 Created`, `204 No Content`), triggers `@Valid` payload validation, and delegates processing to the service layer.
* **Service Layer (`StudentService`):** Encapsulates business rules—including unique email enforcement, partial field merging for `PATCH` requests, and letter-grade computation—while converting between entities and DTOs.
* **Repository Layer (`StudentRepository`):** Extends `JpaRepository<Student, Long>` to provide database CRUD operations and derived queries (`existsByEmail`) without boilerplate SQL.
* **Entity vs. DTO Separation:** `Student` maps directly to the `students` relational table, whereas `StudentRequestDTO`, `StudentPatchDTO`, and `StudentResponseDTO` define strict external API contracts, preventing over-posting attacks and decoupling database schema changes from API consumers.
* **Centralized Error Handling (`GlobalExceptionHandler`):** Uses `@RestControllerAdvice` to intercept `MethodArgumentNotValidException` (`400 Bad Request`), `ResourceNotFoundException` (`404 Not Found`), and `DuplicateEmailException` (`409 Conflict`), returning standardized JSON error responses.

---

## REST API Endpoints & OpenAPI Documentation

Once running, interactive API documentation is available at:
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **OpenAPI JSON Spec:** `http://localhost:8080/v3/api-docs`

| HTTP Method | Endpoint | Description | Success Status | Error Statuses |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/students` | Retrieve all student records | `200 OK` | — |
| `GET` | `/api/v1/students/{id}` | Retrieve a single student by ID | `200 OK` | `404 Not Found` |
| `POST` | `/api/v1/students` | Create a new student record | `201 Created` | `400 Bad Request`, `409 Conflict` |
| `PUT` | `/api/v1/students/{id}` | Fully replace an existing student record | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/students/{id}` | Partially update specific student fields | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/v1/students/{id}` | Delete a student record by ID | `204 No Content` | `404 Not Found` |

---

## How to Run and Test

### 1. Start the Application (VS Code PowerShell)
```powershell
mvn spring-boot:run
```

### 2. Endpoint Verification Commands
```powershell
# Create a student (201 Created)
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students" -Method Post -ContentType "application/json" `
  -Body '{"fullName":"Aarav Sharma","email":"aarav@college.edu","department":"IT","marks":92.5}'

# Retrieve all students (200 OK)
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students" -Method Get

# Partially update marks via PATCH (200 OK)
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students/1" -Method Patch -ContentType "application/json" `
  -Body '{"marks":88.0}'

# Validation failure test (400 Bad Request)
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students" -Method Post -ContentType "application/json" `
      -Body '{"fullName":"","email":"invalid-email","department":"","marks":150}'
} catch {
    $_.ErrorDetails.Message
}
```

### Sample Centralized Validation Error Response (`400 Bad Request`)
```json
{
  "timestamp": "2026-12-09T11:20:00.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "fullName": "Full name is required",
    "email": "Must be a valid email address",
    "department": "Department is required",
    "marks": "Marks cannot exceed 100"
  }
}
```

---

## Learning Reflection
* Understood how Dependency Injection (constructor injection) wires `StudentController`, `StudentService`, and `StudentRepository` cleanly without tight coupling.
* Experienced how separating `StudentRequestDTO` and `StudentPatchDTO` makes full updates (`PUT`) and partial updates (`PATCH`) safe and explicit, while `@RestControllerAdvice` keeps error formatting consistent across the entire API.