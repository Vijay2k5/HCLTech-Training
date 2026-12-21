+--------+                               +------------------+                        +--------------------+
| Client |                               |  Spring Security |                        |  Auth / Student    |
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
    | 4. GET /api/admin/stats                     |                                            |
    |    Header: Authorization: Bearer <JWT>      |                                            |
    |-------------------------------------------->|                                            |
    |                                   5. Extract token, verify                               |
    |                                      signature & expiration,                             |
    |                                      set SecurityContext                                 |
    |                                             | 6. Check RBAC (@PreAuthorize / URL rules)  |
    |                                             |------------------------------------------->|
    | 7. 200 OK (if ADMIN) / 403 Forbidden (if STUDENT)                                        |
    |<-----------------------------------------------------------------------------------------|