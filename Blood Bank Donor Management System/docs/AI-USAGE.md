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