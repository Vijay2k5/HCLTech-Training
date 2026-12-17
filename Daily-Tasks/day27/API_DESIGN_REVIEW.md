# Day 27: REST API Design Review — School Library System

**Base Path:** `/api/v1`  
**Core Resources:** `books`, `members`, `loans`  
**Design Rules Applied:** Plural lowercase nouns (`kebab-case`), URI versioning (`/api/v1`), statelessness (no server-side session state; auth via `Authorization: Bearer <token>`), proper HTTP semantics (safe & idempotent methods), and accurate status codes.

---

## Part 1: School Library REST API Specification

### 1. Books Resource (`/api/v1/books`)

| Operation | HTTP Method | URL | Safe? | Idempotent? | Request Body / Query Params | Success Status & Response | Error Status Codes |
| :--- | :--- | :--- | :---: | :---: | :--- | :--- | :--- |
| **List / Search Books** | `GET` | `/api/v1/books` | Yes | Yes | Query: `?category=SCIENCE&available=true&page=0&size=20` | `200 OK` (Paginated JSON array of books) | `400 Bad Request` (invalid page/filter) |
| **Get Book by ID** | `GET` | `/api/v1/books/{bookId}` | Yes | Yes | Path: `bookId` (e.g., `101`) | `200 OK` (Single book JSON) | `404 Not Found` |
| **Add New Book** | `POST` | `/api/v1/books` | No | No | JSON: `{ "isbn": "...", "title": "...", "author": "...", "totalCopies": 5 }` | `201 Created` + `Location: /api/v1/books/101` + created JSON | `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `409 Conflict` (duplicate ISBN), `422 Unprocessable Entity` |
| **Full Replace Book** | `PUT` | `/api/v1/books/{bookId}` | No | Yes | JSON: Full book representation (all required fields) | `200 OK` (Updated book JSON) | `400 Bad Request`, `403 Forbidden`, `404 Not Found`, `409 Conflict` |
| **Partial Update Book** | `PATCH` | `/api/v1/books/{bookId}` | No | No* | JSON: `{ "totalCopies": 8 }` (only changed fields) | `200 OK` (Updated book JSON) | `400 Bad Request`, `404 Not Found`, `422 Unprocessable Entity` |
| **Delete Book** | `DELETE` | `/api/v1/books/{bookId}` | No | Yes | Path: `bookId` | `204 No Content` (Empty body) | `403 Forbidden`, `404 Not Found`, `409 Conflict` (active loans exist) |

*\*Note: `PATCH` can be implemented idempotently (e.g., setting `totalCopies: 8`), though HTTP does not strictly mandate idempotency for `PATCH`.*

---

### 2. Members Resource (`/api/v1/members`)

| Operation | HTTP Method | URL | Safe? | Idempotent? | Request Body / Query Params | Success Status & Response | Error Status Codes |
| :--- | :--- | :--- | :---: | :---: | :--- | :--- | :--- |
| **List Members** | `GET` | `/api/v1/members` | Yes | Yes | Query: `?grade=10&status=ACTIVE` | `200 OK` (List of member summaries) | `401 Unauthorized`, `403 Forbidden` |
| **Get Member Profile** | `GET` | `/api/v1/members/{memberId}` | Yes | Yes | Path: `memberId` | `200 OK` (Member JSON) | `404 Not Found` |
| **Register Member** | `POST` | `/api/v1/members` | No | No | JSON: `{ "rollNo": "S-104", "fullName": "Ananya K", "email": "..." }` | `201 Created` + `Location: /api/v1/members/42` + member JSON | `400 Bad Request`, `409 Conflict` (duplicate rollNo/email) |
| **Update Member Status** | `PATCH` | `/api/v1/members/{memberId}` | No | Yes | JSON: `{ "status": "SUSPENDED" }` | `200 OK` (Updated member JSON) | `404 Not Found`, `422 Unprocessable Entity` |

---

### 3. Loans (Borrowing & Returning) Resource (`/api/v1/loans`)

| Operation | HTTP Method | URL | Safe? | Idempotent? | Request Body / Query Params | Success Status & Response | Error Status Codes |
| :--- | :--- | :--- | :---: | :---: | :--- | :--- | :--- |
| **Issue a Book (Create Loan)** | `POST` | `/api/v1/loans` | No | No | JSON: `{ "bookId": 101, "memberId": 42, "dueDate": "2026-12-30" }` | `201 Created` + `Location: /api/v1/loans/9001` + loan JSON | `400 Bad Request`, `404 Not Found` (book/member), `409 Conflict` (no copies available or borrow limit reached) |
| **List Member's Loans** | `GET` | `/api/v1/members/{memberId}/loans` | Yes | Yes | Query: `?status=ACTIVE` (2-level shallow nesting) | `200 OK` (Loans for that member) | `404 Not Found` (member missing) |
| **Get Loan Details** | `GET` | `/api/v1/loans/{loanId}` | Yes | Yes | Path: `loanId` | `200 OK` (Loan JSON with fine calculation) | `404 Not Found` |
| **Return a Book (Close Loan)** | `PATCH` | `/api/v1/loans/{loanId}` | No | Yes | JSON: `{ "status": "RETURNED", "returnedAt": "2026-12-28T10:15:00Z" }` | `200 OK` (Closed loan JSON + overdue fine if any) | `404 Not Found`, `409 Conflict` (already returned) |

---

## Part 2: Critique & Fix of 10 Badly Designed Endpoints

| # | Bad Endpoint Design | What Is Wrong (REST Violations) | Corrected REST Endpoint | Why the Fix Is Better |
| :- | :--- | :--- | :--- | :--- |
| **1** | `GET /deleteBook?id=5` | Uses **safe** `GET` method to perform a destructive state-changing delete (web crawlers/prefetchers can accidentally wipe records); uses verb `deleteBook` in URI; passes resource ID in query string instead of path. | `DELETE /api/v1/books/5` (`204 No Content`) | `DELETE` communicates idempotent removal; plural noun `/books/5` identifies the resource cleanly. |
| **2** | `POST /api/v1/getAllBooks` | Uses `POST` (non-cacheable, non-safe) for a read operation; includes verb `getAll` in URL; ignores pagination. | `GET /api/v1/books?page=0&size=20` (`200 OK`) | `GET` is safe, idempotent, and cacheable; plural `/books` represents the collection. |
| **3** | `POST /api/v1/book/create` | Singular noun `book` instead of plural `books`; redundant action verb `/create` (`POST` already means create). | `POST /api/v1/books` (`201 Created` + `Location` header) | Collection URI + `POST` conveys creation without RPC-style verbs. |
| **4** | `PUT /api/v1/books` (with `id` inside JSON body) | `PUT` on a collection URI implies replacing the *entire* book catalog rather than a single book. | `PUT /api/v1/books/{bookId}` (`200 OK`) | Targets the exact resource instance being replaced idempotently. |
| **5** | `GET /api/v1/books/5` returning `200 OK` with `{ "error": "Book not found" }` | Misleading `200 OK` status code masks an error, forcing clients to parse response strings instead of checking HTTP status. | `GET /api/v1/books/5` $\to$ `404 Not Found` with RFC 7807 `ProblemDetail` JSON | Clients and API gateways immediately recognize missing resources via standard `404`. |
| **6** | `POST /api/v1/books` returning `200 OK` without `Location` header | `200 OK` doesn't indicate a new resource was persisted, and omitting `Location` leaves the client guessing the new URI. | `POST /api/v1/books` $\to$ `201 Created` + `Location: /api/v1/books/{id}` | Follows HTTP `201` specification and guides clients to the newly created resource. |
| **7** | `GET /api/v1/schools/1/branches/2/shelves/9/books/5/authors/3` | Deeply nested 6-level URL couples clients tightly to internal hierarchy and breaks if a book moves shelves. | `GET /api/v1/books/5/authors` or `GET /api/v1/authors/3` | Keep URL nesting to a maximum of 2 levels (`/parent/{id}/children`). |
| **8** | `POST /api/v1/loginAndStoreSession` + `GET /api/v1/myBooks` (relying on server `HttpSession`) | Violates **statelessness** by storing client session state in server memory, breaking horizontal scaling across instances. | `POST /api/v1/auth/tokens` + `GET /api/v1/members/{id}/loans` with `Authorization: Bearer <JWT>` | Every request carries self-contained credentials, keeping the REST server stateless. |
| **9** | `POST /api/v1/loans` returning `400 Bad Request` when all copies of a book are already checked out | `400 Bad Request` indicates malformed JSON/syntax, whereas valid syntax failing due to current resource state is a state conflict. | `409 Conflict` (or `422 Unprocessable Entity` for semantic rule failure) | Distinguishes syntax errors (`400`) from business-state conflicts (`409`). |
| **10** | `PUT /api/v1/books/5/updatePrice?price=450` | Uses `PUT` (full replacement) with an action verb `/updatePrice` and passes body state in a query parameter. | `PATCH /api/v1/books/5` with JSON body `{ "price": 450.00 }` (`200 OK`) | `PATCH` applies partial modifications cleanly via the request payload rather than URL query strings. |