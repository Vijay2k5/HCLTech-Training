# Day 30: Validation & Error Handling

**Sprint:** Week 5 · Sprint 3 · Module 6
**Git Commit:** `day-30: validation-error-handling`

Day 30 extends the Books API with request validation, checksum-based ISBN validation, and RFC 7807 error responses with field-level details. It carries forward the JSON/XML, PATCH, nested-author resource, and Swagger UI from Day 29.

## Run and test

Requirements: Java 21 and Maven.

```powershell
mvn spring-boot:run
mvn test
```

The API listens at `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Validation

Create and replace requests use `@Valid` with `@NotBlank`, `@Size`, and `@NotNull` constraints. The custom `@ValidIsbn` validator accepts ISBN-10 and ISBN-13 values with valid check digits; hyphens and whitespace are ignored for validation. PATCH validates only non-null fields.

Invalid DTO fields, malformed JSON, and invalid path parameter types return `400 Bad Request` as `application/problem+json`. Validation responses include an `errors` array with the field name and constraint message. Example responses are in [error-responses.json](./error-responses.json).

Example:

```json
{
  "isbn": "9780000000001",
  "title": "",
  "author": "Author",
  "category": "Fiction",
  "available": true
}
```

The ISBN check digit and title are invalid, so the API returns a `400` Problem Detail listing both errors rather than a `500`.

## Postman

Import [books-api-day30.postman_collection.json](./books-api-day30.postman_collection.json) and run the **Day 30 - Books API** collection in order. It includes a successful create with a generated valid ISBN, an invalid request that asserts the Problem Detail response, and the Day 29 content-negotiation, PATCH, nested-author, and CRUD checks.

## Project structure

```text
day30/
├── books-api-day30.postman_collection.json
├── error-responses.json
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/hcltech/day28/books/
    │   ├── controller/
    │   ├── dto/
    │   ├── exception/
    │   ├── mapper/BookMapper.java
    │   ├── model/Book.java
    │   ├── repository/
    │   ├── service/BookService.java
    │   └── validation/
    └── test/java/com/hcltech/day28/books/
        └── BookApiIntegrationTest.java
```
