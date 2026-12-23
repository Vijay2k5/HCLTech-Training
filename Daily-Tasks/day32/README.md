# Day 32: Spring Data JPA — Part 1

**Sprint:** Week 6 · Sprint 3 · Module 6
**Git Commit:** `day-32: spring-data-jpa`

Day 32 carries the Books API forward with MySQL persistence. JPA entities map books and authors, Spring Data repositories handle persistence and searches, and Flyway owns the schema. Hibernate is set to `ddl-auto=validate`; it checks the migrated schema and does not create or alter tables.

## What changed

- `Book` and `Author` are JPA entities with generated identity IDs and explicit column mappings.
- `BookRepository` extends `JpaRepository<Book, Long>`.
- `findByAuthorContainingIgnoreCase` handles author substring search; an optional-filter JPQL `@Query` handles combined author, category, and availability filters.
- Flyway migration `V1__create_books_schema.sql` creates the authors and books tables, unique ISBN/normalized-author constraints, and the author foreign key.
- The Books API endpoints and validation, JSON/XML, OpenAPI, and Problem Detail behavior are carried forward from Day 31.

## Configure MySQL

Requirements: Java 21, Maven, and MySQL 8 or compatible.

The default connection is `jdbc:mysql://localhost:3306/books_api` with `root` and an empty password. The URL creates the database if it does not exist. Override connection settings with environment variables; never commit local credentials:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/books_api"
$env:DB_USERNAME = "your-user"
$env:DB_PASSWORD = "your-password"
```

Start the API:

```powershell
mvn spring-boot:run
```

Flyway applies pending scripts from `src/main/resources/db/migration` at startup. Verify that `authors`, `books`, and `flyway_schema_history` exist in `books_api`. Data is stored in MySQL and remains available after application restarts.

## API and queries

The API listens at `http://localhost:8080`.

- `GET /api/v1/books?author=ursula` runs the derived case-insensitive author substring method.
- `GET /api/v1/books?author=ursula&category=fantasy&available=true` uses the JPQL filter query.
- `GET /api/v1/authors/{authorId}/books` lists an author's books.

The complete endpoint list and OpenAPI behavior are unchanged from Day 31. Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.

## Validate

Tests use an in-memory H2 database in MySQL compatibility mode and run the same Flyway migration; they do not require a local MySQL instance.

```powershell
mvn test
```

To validate against MySQL, configure the environment variables above and start the application. Check the `books` table after creating a book, restart the application, and retrieve that book again.
