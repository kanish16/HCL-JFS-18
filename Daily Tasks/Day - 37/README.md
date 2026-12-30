# Day 37: Spring Security Authentication & Authorization (`books-api`)

Security upgrade for the **School Library Books REST API**, adding database-backed **BCrypt** authentication, role-based access control (**`USER`** / **`ADMIN`**), both URL-based and `@PreAuthorize` method-level authorization rules, and custom RFC 7807 **`ProblemDetail`** JSON responses for `401 Unauthorized` and `403 Forbidden`.

---

## What Was Implemented

1. **Spring Security Dependency (`pom.xml`)**
    * Added `spring-boot-starter-security` to the existing Spring Boot 3.4.1 / Java 17+ / MySQL 8 / Flyway project.
2. **In-DB Users with BCrypt (`V4__create_users_table.sql`, `UserEntity`, `UserRepository`)**
    * Created the `users` table via Flyway migration `V4__create_users_table.sql` (`id`, `username`, `password`, `role`, `enabled`, `created_at`).
    * Seeded two BCrypt-hashed accounts:
        * `user` / `user123` → `ROLE_USER`
        * `admin` / `admin123` → `ROLE_ADMIN`
    * Implemented `UserEntity` and `UserRepository` (`findByUsername(String username)`).
3. **Custom `UserDetailsService` (`CustomUserDetailsService`)**
    * Loads user credentials, enabled status, and granted authority (`ROLE_USER` / `ROLE_ADMIN`) directly from MySQL.
4. **URL-Based & Method-Level Authorization (`SecurityConfig`, `BookController`)**
    * Enabled `@EnableWebSecurity` and `@EnableMethodSecurity` with stateless HTTP Basic Auth (`SessionCreationPolicy.STATELESS`) and CSRF disabled for REST clients.
    * Configured public access for Swagger/OpenAPI endpoints (`/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`).
    * Enforced role rules both in `SecurityFilterChain` and via `@PreAuthorize` annotations on `BookController`.
5. **Custom 401 & 403 JSON Responses (`CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`)**
    * Replaced default HTML/empty security errors with standardized RFC 7807 `ProblemDetail` (`application/problem+json`) responses containing `title`, `status`, `detail`, `instance`, and `timestamp`.
6. **Swagger UI Basic Auth Support (`OpenApiConfig`)**
    * Added the `basicAuth` HTTP security scheme so roles can be tested directly from the **Authorize** button in Swagger UI.

---

## Access Control Matrix

| Method   | Endpoint                                 |  Unauthenticated   | `ROLE_USER` (`user`) | `ROLE_ADMIN` (`admin`) |
|:---------|:-----------------------------------------|:------------------:|:--------------------:|:----------------------:|
| `GET`    | `/swagger-ui/**`, `/v3/api-docs/**`      |      `200 OK`      |       `200 OK`       |        `200 OK`        |
| `GET`    | `/api/v1/books/**`, `/api/v1/authors/**` | `401 Unauthorized` |       `200 OK`       |        `200 OK`        |
| `POST`   | `/api/v1/books/{id}/borrow`              | `401 Unauthorized` |   `200 OK` / `409`   |    `200 OK` / `409`    |
| `POST`   | `/api/v1/books`, `/api/v1/authors/**`    | `401 Unauthorized` |   `403 Forbidden`    |     `201 Created`      |
| `PUT`    | `/api/v1/books/{id}`                     | `401 Unauthorized` |   `403 Forbidden`    |        `200 OK`        |
| `PATCH`  | `/api/v1/books/{id}`                     | `401 Unauthorized` |   `403 Forbidden`    |        `200 OK`        |
| `DELETE` | `/api/v1/books/{id}`                     | `401 Unauthorized` |   `403 Forbidden`    |    `204 No Content`    |

---

## Files Added & Updated

* **`pom.xml`** — Added `spring-boot-starter-security`.
* **`src/main/resources/db/migration/V4__create_users_table.sql`** — Creates `users` table and seeds `user` and `admin` with BCrypt hashes.
* **`entity/UserEntity.java`** — JPA entity mapped to `users`.
* **`repository/UserRepository.java`** — Repository with `findByUsername(...)`.
* **`security/CustomUserDetailsService.java`** — Bridges MySQL users to Spring Security.
* **`security/CustomAuthenticationEntryPoint.java`** — Returns `401 Unauthorized` `ProblemDetail` JSON.
* **`security/CustomAccessDeniedHandler.java`** — Returns `403 Forbidden` `ProblemDetail` JSON.
* **`config/SecurityConfig.java`** — Configures `BCryptPasswordEncoder`, `SecurityFilterChain`, URL-based rules, and `@EnableMethodSecurity`.
* **`config/OpenApiConfig.java`** — Configures `basicAuth` for Swagger UI testing.
* **`controller/BookController.java`** — Added `@PreAuthorize` rules on endpoints.

---

## Running & Verifying

### 1. Start the Application
```powershell
mvn clean spring-boot:run