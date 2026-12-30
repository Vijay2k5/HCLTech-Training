# AI Review Log

## Generation prompt

> Generate a complete Spring Boot CRUD API for a `Member` entity with a
> controller, DTOs, repository, and service. Include create, list, get, update,
> and delete operations.

The initial generated implementation was reviewed against the REST and
validation checklist. The following defects were corrected before delivery.

## Findings and fixes

| # | Generated-code violation | Risk | Refactoring applied |
| --- | --- | --- | --- |
| 1 | Controller returned the JPA `Member` entity directly. | Persistence details become public API, and serialization can expose future internal fields or relationships. | Controller returns `MemberResponseDto`; requests use `MemberRequestDto`. Entity mapping remains in the service. |
| 2 | Create returned `200 OK`; delete returned a body with `200 OK`. | Responses do not communicate resource creation/deletion semantics. | Create returns `201 Created` and a `Location` header; delete returns `204 No Content`. |
| 3 | Collection routes used action names such as `/createMember` and `/deleteMember/{id}`. | Action-oriented paths are inconsistent and make resource behavior harder to discover. | CRUD uses nouns: `/api/members` and `/api/members/{id}`, with HTTP methods expressing the action. |
| 4 | Request DTOs were accepted without `@Valid` or constraints. | Invalid or incomplete data could enter service and persistence layers. | Request fields use Jakarta constraints; both POST and PUT apply `@Valid`. |
| 5 | Dependencies were injected into controller/service fields with `@Autowired`. | Hidden dependencies complicate testing and permit partially initialized objects. | Dependencies are final and supplied through constructors. |
| 6 | Collection GET loaded and returned every member. | Response size and database work grow without a bound. | Spring Data `Pageable` is used; default size is 20 and maximum size is 100. |
| 7 | Service methods had no transaction boundaries. | Multi-step writes and persistence failures could leave inconsistent work. | Writes use `@Transactional`; reads use `@Transactional(readOnly = true)`. |

## Verification

`mvn test` runs Spring MVC integration tests against the in-memory H2 database.
The tests verify the REST status codes and `Location` header, request
validation, pagination, CRUD behavior, and `404 Not Found` handling.
