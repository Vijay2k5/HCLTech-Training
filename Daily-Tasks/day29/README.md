# Day 29: RESTful API Development — Part 2

**Sprint:** Week 5 · Sprint 3 · Module 6
**Git Commit:** `day-29: restful-api-development`

Day 29 extends the in-memory Day 28 Books API with JSON/XML response negotiation, partial updates, and books nested under authors. It continues the same API model and Java package as Day 28; the project is independently runnable from this directory.

## Run and test

Requirements: Java 21 and Maven.

```powershell
mvn spring-boot:run
mvn test
```

The API listens at `http://localhost:8080`.

### Swagger UI

OpenAPI documentation and the interactive Swagger UI are available at:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Content negotiation

Book responses support `Accept: application/json` and `Accept: application/xml`. For example:

```http
GET /api/v1/books/1
Accept: application/xml
```

Request bodies for create, replace, and patch use `Content-Type: application/json`. The response format for those operations is selected by `Accept`.

### Partial update

`PATCH /api/v1/books/{id}` updates only fields with non-null values. Fields omitted from the request or explicitly set to `null` remain unchanged. Supplied text fields must be non-blank.

```json
{
  "title": "Revised title",
  "available": false
}
```

### Nested author books

`GET /api/v1/authors/{authorId}/books` returns all books associated with an author. Each distinct author name is assigned a numeric `authorId` when its first book is created; the ID is included in book responses. Author IDs and books are held in memory and reset when the application restarts.

```http
GET /api/v1/authors/1/books
Accept: application/json
```

An unknown author ID returns `404 Not Found`.

## Postman

Import `books-api-day29.postman_collection.json` and run the **Day 29 - Books API** collection in order. The requests verify create, JSON and XML responses, filtering, the nested author resource, a partial update (including a null field), replacement, and deletion. The collection's `baseUrl` defaults to `http://localhost:8080`.

## Project structure

```text
day29/
├── books-api-day29.postman_collection.json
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
    │   └── service/BookService.java
    └── test/java/com/hcltech/day28/books/
        └── BookApiIntegrationTest.java
```
