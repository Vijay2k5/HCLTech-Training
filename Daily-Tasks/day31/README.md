# Day 31: API Documentation

**Sprint:** Week 6 · Sprint 3 · Module 6
**Git Commit:** `day-31: api-documentation`

This project carries forward the validated Books API and documents every endpoint using code-first OpenAPI 3.0 annotations. The generated JSON contract is checked in as [openapi.json](./openapi.json).

## Run and explore

Requirements: Java 21 and Maven.

```powershell
mvn spring-boot:run
mvn test
```

The API listens at `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Live OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Export and validate the specification

With the application running, export the current OpenAPI document:

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/v3/api-docs" -OutFile "openapi.json"
```

Validate the checked-in document with the Redocly CLI:

```powershell
npx --yes @redocly/cli lint --extends=minimal --skip-rule=security-defined openapi.json
```

The specification is explicitly generated as OpenAPI `3.0.1`. The security rule is skipped because this training API is intentionally public. It documents request and response schemas, JSON/XML representations, examples, validation errors, not-found responses, duplicate-ISBN conflicts, and the `Location` header on creation.

## Documentation coverage

`@Operation`, `@ApiResponse`, `@Parameter`, `@Schema`, and named examples describe:

- `GET /api/v1/books` and `GET /api/v1/books/{id}`
- `POST /api/v1/books`, `PUT /api/v1/books/{id}`, `PATCH /api/v1/books/{id}`, and `DELETE /api/v1/books/{id}`
- `GET /api/v1/authors/{authorId}/books`

Validation behavior and sample RFC 7807 bodies are also available in [error-responses.json](./error-responses.json).

## Contract approaches

This is a **code-first** contract: controller and DTO annotations generate the OpenAPI document. In a contract-first workflow, teams design and validate the OpenAPI file before implementing the API against it.
