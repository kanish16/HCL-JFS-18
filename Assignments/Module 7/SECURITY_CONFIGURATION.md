# Spring Security and JWT configuration

## Endpoint policy

`SecurityConfig` builds a stateless `SecurityFilterChain`:

| Matcher | Rule |
|---|---|
| `POST /api/auth/login`, `POST /api/auth/register` | `permitAll()` |
| `GET /api/auth/health` | `permitAll()` |
| `GET /api/admin/**` | `hasRole("ADMIN")` |
| `GET /api/student/profile` | `hasAnyRole("STUDENT", "ADMIN")` |
| `GET /api/student/**` | `hasRole("STUDENT")` |
| Anything else | Authenticated by default |

Spring's `hasRole("ADMIN")` checks for the `ROLE_ADMIN` authority. `CustomUserDetailsService` adds the prefix through `.roles("ADMIN")`. Matchers are ordered so `/api/student/profile` is checked before the broader student path. The student dashboard is explicitly STUDENT-only; an ADMIN can use the shared profile endpoint.

CSRF is disabled because this API authenticates with bearer tokens and does not use browser cookies. CORS is disabled because the assignment is exercised locally with Postman. If a browser frontend is added, configure CORS with only its trusted origins, methods, and headers—do not use a wildcard credentialed policy. HTTPS is required in deployment.

The chain sets `SessionCreationPolicy.STATELESS`, so Spring does not create an HTTP session for authentication. The JWT filter runs before `UsernamePasswordAuthenticationFilter`; a disabled servlet-filter registration ensures the filter is not also run outside the Spring Security chain. Missing bearer tokens continue through the chain and are rejected by the authorization entry point if the route needs authentication. Bad/expired bearer tokens fail immediately with a generic 401. The access-denied handler returns 403 when a known user lacks the required role.

## How login and request authentication fit together

1. `AuthController.login` submits username/password to `AuthenticationManager`.
2. Spring calls `CustomUserDetailsService`, which reads the user and role from MySQL. A `DaoAuthenticationProvider` verifies the submitted password with BCrypt.
3. On success, `JwtService` creates an HMAC-signed access token. The response includes its bearer type and lifetime.
4. The client sends the token in the `Authorization` header. `JwtAuthenticationFilter` calls JJWT's signed-claims parser, which validates the HMAC signature and `exp`; expired, modified, malformed, or wrongly signed tokens are rejected.
5. The filter loads the subject from the database, uses current authorities to build an authenticated `UsernamePasswordAuthenticationToken`, and stores it in `SecurityContextHolder`.
6. Spring's request authorization evaluates the matcher and role. It returns 401 for unauthenticated requests and 403 for authenticated users without permission.

Roles live in the `users.role` database column (`ADMIN` or `STUDENT`). Registration creates only STUDENT users. Admin bootstrap is optional and environment-driven; an existing account is not silently promoted.

## JWT and credential safety

- **Expiration:** the default access-token lifetime is 15 minutes (`JWT_EXPIRATION_MS=900000`). `exp` is validated while parsing. After expiration, the client must authenticate again; this API returns 401 and does not silently renew the token.
- **Signature:** `JwtService` requires a Base64-encoded random key of at least 256 bits and uses JJWT's `verifyWith` parsing. A valid signature proves that the token was signed with the configured secret and was not changed; it does not encrypt claims.
- **Statelessness:** the server does not store a login session or access-token record. Each request carries its own token. This simplifies horizontal scaling, but immediate token revocation requires additional infrastructure or short lifetimes.
- **Passwords:** BCrypt is a one-way adaptive password hash with a per-password salt. Plain text or reversible encryption exposes every account if the database is read. Never log passwords or return stored hashes from API responses.
- **Secrets:** the signing key is supplied through `JWT_SECRET`, not checked into Git. Use a secret manager, restrict access, rotate keys with a planned key-ID strategy, and use HTTPS. Environment variables are suitable for this exercise, not always the best production secret store.
- **Access and refresh tokens:** an access token is short-lived and sent to APIs. A refresh token is longer-lived and is used only at a dedicated renewal endpoint; this assignment intentionally does not implement one. A refresh token is a valuable bearer credential: theft can prolong account access. If refresh support is added, store only a hash server-side, rotate it on every use, detect reuse, bind it to a user/device/session, support revocation/logout, protect it from browser script access (often an HttpOnly, Secure, SameSite cookie), and apply CSRF protections if cookies are used. Do not place refresh tokens in URLs or local storage.
