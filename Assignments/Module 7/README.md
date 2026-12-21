# Spring Security and JWT Assignment 7

A Java 21 / Spring Boot 3 REST API demonstrating password-based login, short-lived JWT access tokens, and database-backed ADMIN/STUDENT authorization.

## Architecture

`AuthController` receives validated login and registration requests. `AuthenticationManager` delegates credential checking to Spring Security's `UserDetailsService` and `BCryptPasswordEncoder`. A successful login gets a signed, 15-minute JWT from `JwtService`. On a protected request, `JwtAuthenticationFilter` verifies the signature and expiry, reloads the account and its current database role, and places an authenticated principal in `SecurityContext`. `SecurityConfig` then applies endpoint and role rules before the controller runs. JPA persists accounts and their roles in MySQL.

Registration always creates a STUDENT; it never trusts a client-supplied role. An initial ADMIN can be bootstrapped through environment variables. The access token only contains a subject and timestamps, not a password or role; loading roles from the database also makes role changes effective immediately.

## Spring Initializr dependencies

Select **Maven**, **Java**, **Spring Boot 3.4.4**, Java **21**, and package `com.example.jwtsecurity`. Add:

- Spring Web
- Spring Security
- Spring Data JPA
- Validation
- MySQL Driver
- Spring Boot Starter Test (test scope)

The project also adds JJWT `0.12.6` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) in `pom.xml`; these artifacts are not Spring Initializr starters. H2 is included only for integration tests; the running application uses MySQL.

## Project structure

```text
Module 7/
├── pom.xml
├── README.md
├── SECURITY_FLOW.md
├── SECURITY_CONFIGURATION.md
├── SECURITY_REVIEW.md
├── API_TESTING.md
├── postman/
│   └── JWT Security Assignment.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/example/jwtsecurity/
    │   │   ├── JwtSecurityApplication.java
    │   │   ├── config/
    │   │   │   ├── AdminUserInitializer.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── AdminController.java
    │   │   │   ├── ApiExceptionHandler.java
    │   │   │   ├── AuthController.java
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── AuthResponse.java
    │   │   │   ├── LoginRequest.java
    │   │   │   └── RegisterRequest.java
    │   │   ├── model/
    │   │   │   ├── Role.java
    │   │   │   └── User.java
    │   │   ├── repository/UserRepository.java
    │   │   ├── security/JwtAuthenticationFilter.java
    │   │   └── service/
    │   │       ├── AuthService.java
    │   │       ├── CustomUserDetailsService.java
    │   │       ├── JwtService.java
    │   │       └── UserAlreadyExistsException.java
    │   └── resources/application.properties
    └── test/java/com/example/jwtsecurity/JwtSecurityIntegrationTest.java
```

### Component responsibilities and key Spring concepts

- `@SpringBootApplication` starts component scanning, auto-configuration, and the embedded web server.
- `@Entity` maps `User` to the `users` table. `@Enumerated(EnumType.STRING)` persists the role by name instead of a fragile numeric ordinal.
- `JpaRepository` provides database operations; `findByUsername` is implemented by Spring Data from its method name.
- DTO records define the JSON contract. `@Valid` runs Jakarta validation before controller logic; registration constrains usernames and requires a 12-character password.
- `PasswordEncoder` is a `BCryptPasswordEncoder`; registration hashes before persistence and login uses Spring Security's `AuthenticationManager` to compare hashes.
- `UserDetailsService` translates a database user into Spring Security's principal and `ROLE_...` authority.
- `OncePerRequestFilter` runs once per request. It extracts `Bearer` tokens, verifies them, loads the current role, and sets the `SecurityContext`.
- `SecurityFilterChain` is the modern Spring Security configuration mechanism. It is stateless and uses `requestMatchers`, `hasRole`, and `hasAnyRole`.
- `@RestController` serves JSON; `@RestControllerAdvice` maps validation and expected application errors to HTTP responses.
- `CommandLineRunner` creates an ADMIN only when both `ADMIN_USERNAME` and `ADMIN_PASSWORD` are configured. It does not overwrite existing accounts.

## MySQL and configuration

Create a local database (or let a local MySQL administrator create it):

```sql
CREATE DATABASE jwt_security CHARACTER SET utf8mb4;
```

`application.properties` reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; local defaults target `localhost:3306/jwt_security` and MySQL's `root` account with an empty password. Set these environment variables to match your local MySQL. Do not copy local defaults into production. Hibernate `ddl-auto=update` is convenient for this exercise; use reviewed schema migrations and a least-privilege database account in a deployed system.

Set a fresh random Base64 key (at least 32 random bytes for HS256) in PowerShell, without putting the value in source control:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Use the same PowerShell session to start the application. Set test ADMIN credentials when running locally:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "ChangeThisTestAdminPass123!"
$env:JWT_EXPIRATION_MS = "900000"
mvn spring-boot:run
```

The example ADMIN password is a local test value only; replace it and never use it in a real environment. Alternatively, set the same variables in IntelliJ's Run Configuration. The app deliberately fails to start if `JWT_SECRET` is absent, malformed, or too short.

The integration test uses an in-memory H2 database and a test-only signing key; these are not used by the running application. Run tests/package with `mvn test` and start with `mvn spring-boot:run`. The default base URL is `http://localhost:8080`. Full requests and responses are in [API_TESTING.md](API_TESTING.md); import the Postman collection under `postman/`.

## Related guides

- [Authentication flow diagram](SECURITY_FLOW.md)
- [Spring Security/JWT configuration and concepts](SECURITY_CONFIGURATION.md)
- [Security configuration review](SECURITY_REVIEW.md)
- [Postman and API testing](API_TESTING.md)
