# AI-USAGE.md

Log of AI-assisted code generation, human review findings, and fixes for the **Blood Bank Donor Management System** (`Spring Boot 3.3.4`, `Java 21`, `PostgreSQL`).

## Entry 1: Blood Request Module Boilerplate (`/api/v1/requests`)

* **Date:** 2026-12-17
* **Tool / Surface:** GitHub Copilot Chat (IntelliJ IDEA)
* **Module:** Blood Requests (`BloodRequestCreateDto`, `BloodRequestResponseDto`, `BloodRequestService`, `BloodRequestController`)

### 1. Prompt Summary
> Requested Copilot to scaffold DTO records, `BloodRequestService`, and `BloodRequestController` reusing existing `BloodRequestJpaEntity`, `SpringDataBloodRequestRepository`, `@ValidBloodComponent`, and `@ApiErrorResponses` with constructor DI, `201 Created` + `Location`, and paginated `GET`.

### 2. Files Generated / Modified
* `src/main/java/com/bloodbank/bloodbankdonormanagementsystem/dto/BloodRequestCreateDto.java`
* `src/main/java/com/bloodbank/bloodbankdonormanagementsystem/dto/BloodRequestResponseDto.java`
* `src/main/java/com/bloodbank/bloodbankdonormanagementsystem/service/BloodRequestService.java`
* `src/main/java/com/bloodbank/bloodbankdonormanagementsystem/controller/BloodRequestController.java`

### 3. Issues Found During Review & Fixes Applied

| #     | File                     | Issue in Copilot Output                                                                                                           | Fix Applied                                                                                                                           |
|:------|:-------------------------|:----------------------------------------------------------------------------------------------------------------------------------|:--------------------------------------------------------------------------------------------------------------------------------------|
| 1     | `BloodRequestCreateDto`  | Missing `@Min(1)` / `@Max(20)` on `unitsRequired` and `@Size(max = 120)` on `hospitalName` to match `V3` DDL `CHECK` constraints. | Added `@Min(1)`, `@Max(20)`, `@Size(max = 120)`, and `@ValidBloodComponent`.                                                          |
| 2     | `BloodRequestService`    | Threw generic `RuntimeException` on missing `requestId`, which would map to `500` instead of `404`.                               | Changed to `NoSuchElementException` so `GlobalRestExceptionHandler` returns RFC 7807 `404 Not Found`.                                 |
| 3     | `BloodRequestService`    | Missing `@Transactional` on write methods and allowed cancelling an already `FULFILLED` request.                                  | Added `@Transactional` / `@Transactional(readOnly = true)` and guarded `cancelRequest()` against `FULFILLED` status (`409 Conflict`). |
| 4     | `BloodRequestController` | Returned `200 OK` on `POST` without a `Location` header or omitted `@ApiErrorResponses`.                                          | Updated to `ResponseEntity.created(location).body(created)` and added `@ApiErrorResponses`.                                           |

### 4. Verification
* **Build & Tests:** `./mvnw clean test package`
* **Live API Check (Swagger UI / PowerShell):**
    * `POST /api/v1/requests` → `201 Created` with `Location` header
    * `POST /api/v1/requests` with `unitsRequired: 25` → `400 Bad Request` (`ProblemDetail`)
    * `GET /api/v1/requests?page=0&size=5&sort=urgency,asc` → `200 OK` (`Page<BloodRequestResponseDto>`)
    * `DELETE` / `PATCH` cancel on a `FULFILLED` request → `409 Conflict`


## SecurityFilterChain Review (GitHub Copilot) — 2026-12-28

**Scope:** `application.properties`, `SecurityConfig.java`, `JwtAuthenticationFilter.java`  
**Prompt focus:** Audited `SecurityFilterChain` for overly permissive matchers, rule ordering, `401`/`403` `ProblemDetail` handling, CSRF/stateless/CORS config, and JWT filter validation.

| #     | Copilot Finding                                                                                                      | Severity | Verification Decision | Reason / Action Taken                                                                                            |
|:------|:---------------------------------------------------------------------------------------------------------------------|:---------|:----------------------|:-----------------------------------------------------------------------------------------------------------------|
| 1     | Committed fallback JWT HMAC secret in `application.properties` (line 18)                                             | CRITICAL | **Accepted**          | Should use `${JWT_SECRET}` without a committed fallback in production; local dev uses environment configuration. |
| 2     | `/api/v1/requests/**` permits every HTTP method for `HOSPITAL` (`SecurityConfig.java`, line 40)                      | HIGH     | **Accepted**          | Tighten to explicit `HttpMethod` matchers + `OwnershipGuard`.                                                    |
| 3     | `/api/v1/donors/**` permits every HTTP method for `DONOR` (`SecurityConfig.java`, line 42)                           | HIGH     | **Accepted**          | Restrict destructive/admin methods to `ADMIN`/`STAFF` and enforce self-access via `OwnershipGuard`.              |
| 4     | Missing custom `401` `AuthenticationEntryPoint` and `403` `AccessDeniedHandler` (`SecurityConfig.java`, lines 32–45) | MEDIUM   | **Accepted**          | Add JSON `ProblemDetail` responses to match `GlobalRestExceptionHandler`.                                        |
| 5     | `/api/v1/auth/**` is entirely public (`SecurityConfig.java`, line 35)                                                | MEDIUM   | **Accepted**          | Whitelist exact endpoints (`/login`, `/refresh`, `/logout`) instead of a wildcard.                               |
| 6     | Swagger/OpenAPI routes public in every profile (`SecurityConfig.java`, lines 34–35)                                  | MEDIUM   | **Modified**          | Kept public in local/demo profile for review; restrict by profile/role in production.                            |
| 7     | Case-sensitive `Bearer ` parsing; malformed tokens become anonymous (`JwtAuthenticationFilter.java`, lines 35–48)    | MEDIUM   | **Accepted**          | Use case-insensitive prefix check, trim token, and return explicit JSON `401` on invalid tokens.                 |
| 8     | No explicit CORS policy (`SecurityConfig.java`, lines 32–45)                                                         | LOW      | **Deferred**          | Not blocking while testing via Swagger UI/Postman; configure when a cross-origin frontend is added.              |

**Additional validations confirmed:**
- Rule ordering is valid (`POST /requests`, `GET /units` precede broader rules; `anyRequest().authenticated()` is last).
- JWT expiry, HMAC tampering, and `type == "access"` are verified in `JwtService.java`.
- `CSRF` disabled and `SessionCreationPolicy.STATELESS` are appropriate for bearer-token-only stateless auth (non-cookie refresh tokens).