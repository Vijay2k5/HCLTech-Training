# Day 27: REST API Design Principles

**Sprint:** Week 5 · Sprint 3 · Module 6  
**Git Commit:** `day-27: rest-design-principles`  
**Done When:** Every API endpoint uses plural resource nouns, proper HTTP methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), and accurate HTTP status codes (`200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `422`).

---

## Overview

This folder (`day27-rest-design-principles`) contains the **School Library REST API Design Specification** and a **10-Endpoint REST Critique & Remediation Table** in `API_DESIGN_REVIEW.md`. It establishes clean URI conventions (`/api/v1/...`), safe and idempotent HTTP method semantics, stateless authentication headers, and accurate status-code contracts prior to controller implementation on Day 28.

---

## Key Concepts Covered

- **Resource-Oriented URIs:** Uses plural nouns (`/books`, `/members`, `/loans`), URI versioning (`/api/v1`), and shallow nesting (max 2 levels) instead of RPC-style action verbs.
- **HTTP Method Semantics:**
  - `GET`: Safe and idempotent read/search operations (`200 OK`).
  - `POST`: Non-idempotent resource creation returning `201 Created` + `Location` header.
  - `PUT`: Idempotent full resource replacement (`200 OK`).
  - `PATCH`: Partial resource modification (`200 OK`).
  - `DELETE`: Idempotent resource deletion returning `204 No Content`.
- **Accurate HTTP Status Codes:** Distinguishes client syntax errors (`400`), authentication (`401`), authorization (`403`), missing resources (`404`), business-state conflicts (`409`), and semantic validation errors (`422`).
- **Statelessness:** Replaces server-side `HttpSession` state with self-contained `Bearer` token headers per request.

---

## Project Structure

```text
day27-rest-design-principles/
├── README.md
└── API_DESIGN_REVIEW.md