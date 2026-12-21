# Day 28: RESTful API Development — Part 1

**Sprint:** Week 5 · Sprint 3 · Module 6

**Git Commit:** `day-28: restful-api-development`

**Done When:** Every Books API endpoint uses the correct HTTP method and returns its expected status code. The Postman collection verifies create, read, update, delete, and search behavior.

---

## Overview

This Maven project builds a Books API with Spring Boot 3.3 and Java 21. It uses in-memory storage, Java `record` DTOs, a mapping layer, and REST endpoints under `/api/v1/books`. Data stays in memory only while the application is running.

The ready-to-import Postman collection is `books-api.postman_collection.json`. Its requests run in order: creating a book saves the generated ID for the later get, update, and delete requests.

## API Endpoints

| Method | Endpoint | Purpose | Success response |
|---|---|---|---|
| `GET` | `/api/v1/books` | List books; optionally filter by `author`, `category`, and `available` | `200 OK` |
| `GET` | `/api/v1/books/{id}` | Retrieve a book by ID | `200 OK` |
| `POST` | `/api/v1/books` | Create a book | `201 Created`, JSON body, and `Location` header |
| `PUT` | `/api/v1/books/{id}` | Replace all fields of a book | `200 OK` |
| `DELETE` | `/api/v1/books/{id}` | Delete a book | `204 No Content` |

Search filters can be combined. Author search is case-insensitive and matches part of the author name; category matching is case-insensitive and exact; availability accepts `true` or `false`.

```text
GET /api/v1/books?author=ursula&category=Science%20Fiction&available=true
```

### Example request body

```json
{
  "isbn": "9780000000001",
  "title": "The Left Hand of Darkness",
  "author": "Ursula K. Le Guin",
  "category": "Science Fiction",
  "available": true
}
```

The same complete representation is required for `PUT`. `isbn`, `title`, `author`, and `category` must be non-blank; `available` must be present.

### Status codes

- `200 OK` — successful list, get, or replacement.
- `201 Created` — successful creation; `Location` points to `/api/v1/books/{id}`.
- `204 No Content` — successful deletion; response body is empty.
- `400 Bad Request` — invalid request or bean validation failure.
- `404 Not Found` — requested book ID does not exist.
- `409 Conflict` — ISBN is already used by another book.

## Run the application

Requirements: Java 21 and Maven.

```powershell
mvn spring-boot:run
```

The API listens at `http://localhost:8080`. To run the automated tests:

```powershell
mvn test
```

## Swagger UI

The interactive OpenAPI documentation is available at `http://localhost:8080/swagger-ui/index.html`, with the generated specification at `http://localhost:8080/v3/api-docs`.

## Test with Postman

1. Start the application.
2. In Postman, choose **Import** and select `books-api.postman_collection.json`.
3. Run the **Day 28 - Books API** collection in order.
4. Confirm each request's test passes. The collection asserts the expected status codes, the create `Location` header, filtered search results, and the empty `204` response.

The collection's default `baseUrl` is `http://localhost:8080`. Change that collection variable if the server runs on another host or port.

## Project Structure

```text
day28/
├── books-api.postman_collection.json
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/hcltech/day28/books/
    │   ├── BooksApiApplication.java
    │   ├── controller/BookController.java
    │   ├── dto/
    │   ├── exception/
    │   ├── mapper/BookMapper.java
    │   ├── model/Book.java
    │   ├── repository/
    │   └── service/BookService.java
    └── test/java/com/hcltech/day28/books/
        └── BookApiIntegrationTest.java
```
