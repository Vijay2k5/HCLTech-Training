# Day 33: Spring Data JPA — Part 2

**Sprint:** Week 6 · Sprint 3 · Module 6

Day 33 extends the persistent Books API with a bidirectional Author–Book relationship, paginated fetch queries, transactional borrowing, and optimistic locking. Existing routes, request validation, JSON/XML responses, and Problem Details are retained.

## What changed

- `Author.books` is the inverse `@OneToMany`; `Book.author` owns the `@ManyToOne` foreign key. New books and author changes keep both sides of the association in sync.
- `GET /api/v1/books/page` accepts Spring `page`, `size`, and `sort` parameters and returns a stable page envelope. Filtering supports `author`, `category`, and `available`.
- The pageable JPQL query uses `JOIN FETCH book.author` so the result mapping has the author loaded in one query. Its separate `countQuery` counts matching books without a fetch join.
- `POST /api/v1/books/{id}/borrow` runs in a transaction and marks an available book unavailable. Failed outer work rolls the change back; borrowing an unavailable book returns `409 Conflict`.
- `Book.version` uses `@Version`. Responses expose the version, and optional `version` fields on PUT/PATCH and query parameter on borrow reject stale clients with `409`. Concurrent JPA optimistic-lock failures are also mapped to `409`.
- Flyway migration `V2__add_book_version_column.sql` removes the previously duplicated author-name column and adds the version column. `ddl-auto=validate` remains enabled.

## Run and configure

Requirements: Java 21, Maven, and MySQL 8 or compatible. The default connection is `jdbc:mysql://localhost:3306/books_api`.

Override connection settings using environment variables:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/books_api"
$env:DB_USERNAME = "your-user"
$env:DB_PASSWORD = "your-password"
```

Start the API:

```powershell
mvn spring-boot:run
```

Flyway applies pending migrations at startup. Swagger UI is available at `http://localhost:8080/swagger-ui/index.html`.

## Examples

```text
GET  /api/v1/books/page?page=0&size=10&sort=title,asc&author=ursula
POST /api/v1/books/1/borrow?version=0
```

Use the latest `version` returned by a book response when updating:

```json
{
  "title": "Revised title",
  "version": 1
}
```

Omitting the version retains compatibility with existing clients, while database optimistic locking still protects concurrent writes.

## Validate

Integration tests run against H2 in MySQL compatibility mode and execute both Flyway migrations; no local MySQL server is needed:

```powershell
mvn test
```

Tests cover existing API behavior, page sorting and total counts, borrow success and conflict, transaction rollback, and stale-version conflict handling.
