# JWT authentication flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Auth as AuthController
    participant Manager as AuthenticationManager
    participant Details as CustomUserDetailsService
    participant DB as MySQL / UserRepository
    participant JWT as JwtService
    participant Filter as JwtAuthenticationFilter
    participant Security as SecurityFilterChain / SecurityContext
    participant API as Protected controller

    Client->>Auth: POST /api/auth/login (username, password)
    Auth->>Manager: authenticate credentials
    Manager->>Details: loadUserByUsername(username)
    Details->>DB: findByUsername
    DB-->>Details: hash and persisted role
    Details-->>Manager: UserDetails + ROLE_ authority
    Manager->>Manager: BCrypt matches raw password to stored hash
    Manager-->>Auth: authenticated principal (or authentication failure)
    Auth->>JWT: generateToken(username)
    JWT-->>Auth: signed token with sub, iat, exp
    Auth-->>Client: 200 + accessToken, tokenType, expiresInSeconds

    Client->>Filter: GET protected URL + Authorization: Bearer <JWT>
    Filter->>JWT: verify signature, parse claims, check expiration
    JWT-->>Filter: verified subject (or invalid/expired)
    Filter->>Details: reload user and current role
    Details->>DB: findByUsername
    DB-->>Details: current account and role
    Details-->>Filter: UserDetails + authorities
    Filter->>Security: set authenticated principal in SecurityContext
    Security->>Security: requestMatchers + hasRole/hasAnyRole
    Security->>API: continue when permitted (otherwise 401/403)
    API-->>Client: 200 JSON response
```

If login credentials are incorrect, login returns **401 Unauthorized** and no token. A missing token on a protected route also returns 401. A malformed, incorrectly signed, or expired bearer token is rejected with 401. A valid student token on an ADMIN-only route is authenticated but denied with **403 Forbidden**.

## JWT structure

A JWT is three Base64URL-encoded sections separated by dots:

```text
header.payload.signature
```

- **Header:** identifies the token type and signing algorithm, for example `{"alg":"HS256","typ":"JWT"}`.
- **Payload:** this app uses `sub` for username, `iat` for issue time, and `exp` for expiry time. This data is signed, not encrypted—anyone holding the token can decode it.
- **Signature:** JJWT signs the encoded header and payload with the configured server key. The server verifies that signature and expiry before trusting the subject.

Never put passwords, secrets, or private/sensitive profile data in a JWT payload. Send tokens only over HTTPS and in the `Authorization: Bearer <token>` header.
