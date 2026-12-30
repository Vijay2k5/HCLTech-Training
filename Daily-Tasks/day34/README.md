# Day 34: AI Integration with Spring Boot

**Sprint:** Week 6 · Sprint 3 · Module 6

**Topic:** Generate a Spring Boot CRUD module with Copilot, then review and refactor the output against REST and validation practices.

## Deliverable

This standalone Maven application implements CRUD for members under
`com.hcltech.booksapi.member`. It uses a JPA entity for persistence, request
and response DTOs at the API boundary, constructor injection, Bean Validation,
transactional service methods, and a paginated collection endpoint.

## Review outcome

Seven generated-code violations were documented and corrected in
[`AI_REVIEW_LOG.md`](AI_REVIEW_LOG.md):

1. Returning persistence entities from controller methods.
2. Returning `200 OK` after creating a resource.
3. Using action verbs in collection URLs.
4. Omitting `@Valid` on request bodies.
5. Injecting dependencies into fields.
6. Returning an unbounded collection.
7. Omitting transaction boundaries from service operations.

## Run

Requirements: Java 21 and Maven. H2 runs in-memory; no external database is
required.

From this directory:

```powershell
mvn spring-boot:run
```

The API is available at `http://localhost:8080/api/members`.

## Endpoints

| Method | Path | Result |
| --- | --- | --- |
| `POST` | `/api/members` | Creates a member; `201 Created` and `Location` header |
| `GET` | `/api/members?page=0&size=20` | Returns a bounded page of members |
| `GET` | `/api/members/{id}` | Returns one member or `404 Not Found` |
| `PUT` | `/api/members/{id}` | Replaces a member |
| `DELETE` | `/api/members/{id}` | Deletes a member; `204 No Content` |

Page sizes default to 20 and are capped at 100. Request validation errors return
`400 Bad Request`; duplicate email addresses return `409 Conflict`.

Example create request:

```json
{
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "membershipType": "STANDARD"
}
```

## Validate

```powershell
mvn test
```

Integration tests exercise create/read/update/delete, pagination, validation,
and not-found behavior.

## Commit

```powershell
git add Daily-Tasks/day34-ai-integration-spring-boot
git commit -m "day-34: ai-integration-spring-boot"
```
