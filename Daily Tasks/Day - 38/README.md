# Day 38: JWT Authentication, Refresh Token Rotation & Logout (`books-api`)

Stateless JWT security layer for the **School Library Books REST API**, built with **Spring Boot 3.4.1**, **Java 21**, **MySQL 8.0**, **Flyway**, **Spring Security**, and **JJWT 0.12.6**. Implements `/auth/login`, `/auth/refresh` (with DB-persisted token rotation), `/auth/logout`, a custom `JwtAuthenticationFilter`, 5-minute access token expiry, and RFC 7807 `ProblemDetail` JSON rejection for tampered or expired tokens.

---

## Features Implemented

1. **JWT Login (`POST /api/v1/auth/login`)**
    * Authenticates credentials against MySQL `users` using `BCryptPasswordEncoder` and `AuthenticationManager`.
    * Issues a **5-minute HS256 access JWT** (`expiresInSeconds: 300`) and a **7-day UUID refresh token** stored in the `refresh_tokens` table.
2. **Refresh Token Rotation (`POST /api/v1/auth/refresh`)**
    * Validates that the refresh token exists, is not revoked, and has not expired.
    * Marks the used refresh token as `revoked = true` and issues a fresh access JWT + new refresh token pair.
3. **Logout (`POST /api/v1/auth/logout`)**
    * Revokes the submitted refresh token in MySQL and returns `204 No Content` so it cannot be reused.
4. **Custom `JwtAuthenticationFilter`**
    * Runs once per request before `UsernamePasswordAuthenticationFilter`.
    * Parses and verifies `Authorization: Bearer <token>` signatures and expiration timestamps.
    * Rejects expired or tampered tokens immediately with **`401 Unauthorized`** RFC 7807 `ProblemDetail` JSON.
5. **OpenAPI / Swagger UI Bearer Auth (`OpenApiConfig`)**
    * Configured the `bearerAuth` HTTP Bearer JWT security scheme so tokens can be tested via the **Authorize** button in Swagger UI.

---

## Auth Flow Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client as Postman / Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as AuthController / AuthService
    participant API as BookController
    participant DB as MySQL (users, refresh_tokens)

    Note over Client,DB: 1. Login (5-min Access JWT + 7-day Refresh Token)
    Client->>Auth: POST /api/v1/auth/login {username, password}
    Auth->>DB: Verify BCrypt password & role
    Auth->>DB: Save refresh_token (revoked=false)
    Auth-->>Client: 200 OK {accessToken (5m), refreshToken}

    Note over Client,DB: 2. Authorized Request (Valid Access JWT)
    Client->>Filter: GET /api/v1/books (Bearer <accessToken>)
    Filter->>Filter: Verify HS256 signature & exp
    Filter->>API: Forward with SecurityContext
    API-->>Client: 200 OK [books...]

    Note over Client,DB: 3. Tampered or Expired Token
    Client->>Filter: GET /api/v1/books (Bearer <tampered/expired>)
    Filter->>Filter: JwtException / ExpiredJwtException
    Filter-->>Client: 401 Unauthorized (ProblemDetail JSON)

    Note over Client,DB: 4. Refresh Token Rotation
    Client->>Auth: POST /api/v1/auth/refresh {refreshToken}
    Auth->>DB: Check exists, !revoked, not expired
    Auth->>DB: Mark old refresh_token revoked=true
    Auth->>DB: Save new refresh_token
    Auth-->>Client: 200 OK {newAccessToken (5m), newRefreshToken}

    Note over Client,DB: 5. Logout (Revokes Refresh Token)
    Client->>Auth: POST /api/v1/auth/logout {newRefreshToken}
    Auth->>DB: Mark refresh_token revoked=true
    Auth-->>Client: 204 No Content