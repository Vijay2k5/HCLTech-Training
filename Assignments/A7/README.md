# Assignment 7: Spring Security and JWT — Role-Based Authentication API

---

## Problem Statement

1. Draw and explain the login-to-protected-request flow for a token-based application.
2. Configure one public endpoint and at least two protected endpoints.
3. Implement role-based authorization (`RBAC`) for two roles: `ADMIN` and `STUDENT`.
4. Explain token expiry, signature validation, and refresh-token risks.
5. Review a sample security configuration and list at least five possible weaknesses or missing controls.

---

## Login-to-Protected-Request Flow Diagram

```text
+--------+                               +------------------+                        +--------------------+
| Client |                               |  Spring Security |                        |  Auth / Protected  |
|        |                               |  JwtAuthFilter   |                        |  Controller        |
+---+----+                               +--------+---------+                        +---------+----------+
    |                                             |                                            |
    | 1. POST /api/auth/login (user, pass)        |                                            |
    |-------------------------------------------->| (Permitted public endpoint)                |
    |                                             |------------------------------------------->|
    |                                             |                                  2. Verify credentials
    |                                             |                                     & sign JWT (HS256)
    | 3. 200 OK { "token": "<JWT>" }              |                                            |
    |<-----------------------------------------------------------------------------------------|
    |                                             |                                            |
    | 4. GET /api/admin/reports                   |                                            |
    |    Header: Authorization: Bearer <JWT>      |                                            |
    |-------------------------------------------->|                                            |
    |                                   5. Extract token, verify                               |
    |                                      signature & expiration,                             |
    |                                      set SecurityContext                                 |
    |                                             | 6. Check RBAC URL authorization rules      |
    |                                             |------------------------------------------->|
    | 7. 200 OK (if ADMIN) / 403 Forbidden (if STUDENT)                                        |
    |<-----------------------------------------------------------------------------------------|
```

* **Authentication (Steps 1–3):** The client submits credentials to `/api/auth/login`. `AuthenticationManager` validates them using `BCryptPasswordEncoder`. Upon success, `JwtService` signs a stateless JWT containing the username (`sub`), role claims, issue time (`iat`), and expiration (`exp`).
* **Authorization (Steps 4–7):** Subsequent requests attach `Authorization: Bearer <token>`. `JwtAuthFilter` intercepts the request before `UsernamePasswordAuthenticationFilter`, verifies the HMAC signature and expiry, and populates `SecurityContextHolder`. Spring Security then evaluates role-based URL rules.

---

## Project Structure

```text
assignment7-spring-security-jwt/
├── pom.xml                                                          # Spring Security & JJWT dependencies
├── README.md                                                        # Flow diagram, RBAC matrix & security checklist
└── src/main/
    ├── java/com/hcltech/securitydemo/
    │   ├── SecurityDemoApplication.java                             # Main Spring Boot entry point
    │   ├── config/
    │   │   └── SecurityConfig.java                                  # Stateless SecurityFilterChain & RBAC rules
    │   ├── controller/
    │   │   └── DemoSecurityController.java                          # Login, public, student & admin endpoints
    │   ├── dto/
    │   │   ├── AuthRequest.java                                     # Login request payload
    │   │   └── AuthResponse.java                                    # JWT response payload
    │   └── security/
    │       ├── JwtService.java                                      # Token generation, parsing & verification
    │       └── JwtAuthFilter.java                                   # OncePerRequestFilter for Bearer tokens
    └── resources/
        └── application.properties                                   # Test JWT secret & expiration config
```

---

## Endpoint Authorization Matrix

| HTTP Method | Endpoint | Access Rule | Unauthenticated | `ROLE_STUDENT` | `ROLE_ADMIN` |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `POST` | `/api/auth/login` | `permitAll()` | `200 OK` | `200 OK` | `200 OK` |
| `GET` | `/api/public/health` | `permitAll()` | `200 OK` | `200 OK` | `200 OK` |
| `GET` | `/api/student/profile` | `hasAnyRole("STUDENT", "ADMIN")` | `401 Unauthorized` | `200 OK` | `200 OK` |
| `GET` | `/api/admin/reports` | `hasRole("ADMIN")` | `401 Unauthorized` | `403 Forbidden` | `200 OK` |

### Test Credentials (For Lab Evaluation Only)
* **Student:** `student1` / `StudentPass123` (`ROLE_STUDENT`)
* **Admin:** `admin1` / `AdminPass123` (`ROLE_ADMIN`)

---

## How to Run & Verify (VS Code PowerShell)

### 1. Start the Server
```powershell
mvn spring-boot:run
```

### 2. Test Public, Protected, and RBAC Endpoints
```powershell
# Public endpoint (200 OK)
Invoke-RestMethod -Uri "http://localhost:8080/api/public/health" -Method Get

# Login as STUDENT
$studentLogin = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post `
  -ContentType "application/json" -Body '{"username":"student1","password":"StudentPass123"}'
$studentHeaders = @{ Authorization = "Bearer $($studentLogin.token)" }

# Access student endpoint as STUDENT (200 OK)
Invoke-RestMethod -Uri "http://localhost:8080/api/student/profile" -Method Get -Headers $studentHeaders

# Attempt admin endpoint as STUDENT (403 Forbidden)
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/admin/reports" -Method Get -Headers $studentHeaders
} catch {
    $_.ErrorDetails.Message
}
```

---

## Token Security Analysis

* **Token Expiry (`exp` Claim):** Short-lived access tokens (15 minutes in this demo) minimize exposure if a token is stolen, since stateless JWTs cannot be revoked instantly without a server-side denylist.
* **Signature Validation:** The server verifies the cryptographic HMAC-SHA256 signature computed over the Base64Url-encoded header and payload using its secret key. Any tampering with claims (e.g., modifying `roles` from `STUDENT` to `ADMIN`) invalidates the signature and rejects the token.
* **Refresh-Token Risks:** Long-lived refresh tokens are high-value targets if stolen from browser `localStorage` via XSS. They should be stored in `HttpOnly`, `Secure`, `SameSite=Strict` cookies, rotated on every use, and revoked immediately upon suspected replay.

---

## Security Configuration Review Checklist

| # | Weakness / Missing Control | Security Impact | Recommended Fix |
| :--- | :--- | :--- | :--- |
| 1 | Over-permissive fallback (`anyRequest().permitAll()`) | New endpoints default to public access. | End the matcher chain with `.anyRequest().authenticated()`. |
| 2 | Hardcoded weak JWT secret | Vulnerable to offline brute-force key cracking. | Inject a 256-bit+ high-entropy key via environment variables or a secrets manager. |
| 3 | Plaintext passwords (`NoOpPasswordEncoder`) | Database compromise exposes raw user passwords. | Use `BCryptPasswordEncoder` or `Argon2PasswordEncoder`. |
| 4 | Wildcard CORS (`AllowedOrigins("*")`) | Allows arbitrary external domains to call the API. | Whitelist only trusted frontend origins explicitly. |
| 5 | Missing `alg` / expiration enforcement | Allows unsigned (`alg: none`) or non-expiring token replay. | Enforce explicit `SecretKey` verification and check `exp` on every request. |

---

## Learning Reflection

* Implemented stateless Spring Security 6 authentication using a custom `OncePerRequestFilter` (`JwtAuthFilter`) and `SessionCreationPolicy.STATELESS`.
* Clearly distinguished authentication failures (`401 Unauthorized` when tokens are missing/invalid) from authorization failures (`403 Forbidden` when authenticated users lack the required role).