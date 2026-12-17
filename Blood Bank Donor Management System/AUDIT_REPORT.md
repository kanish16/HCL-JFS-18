# Audit Report

## Executive Summary

- **Overall readiness:** 76/100
- **PRESENT:** 12
- **PARTIAL:** 5
- **MISSING:** 1

The project has a strong Spring Boot, JPA/Flyway, validation, and API structure. The main gaps are real DB-level pagination, HTTPS/security implementation, repository hygiene details, and stronger encapsulation around mutable Java setters.

## Summary Table

| Concept                              | Status  | Exact File Path(s) & Line(s)                                                                                                                                                   | Notes / Findings                                                                                                                                                           |
|--------------------------------------|---------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Encapsulation                        | PARTIAL | `src/main/java/.../model/Donor.java:9-10, 139-151`                                                                                                                             | Private fields and domain methods exist, but public mutator setters and LocalDate.now()-based domain methods reduce controlled access/time-testability.                    |
| Abstraction & polymorphism           | PRESENT | `repository/CrudRepository.java:13`, `strategy/CompatibilityStrategy.java:7-9`, `strategy/RedBloodCellCompatibilityStrategy.java`, `strategy/PlasmaCompatibilityStrategy.java` | Interfaces and implementations support interchangeable repository and compatibility behavior.                                                                              |
| Inheritance / composition            | PRESENT | `model/BaseEntity.java:5-6`, `model/AppUser.java:5`, `model/AdminUser.java:3`, `model/Donor.java:9-10`                                                                         | Shared base identity/audit fields and user/domain inheritance are implemented.                                                                                             |
| Separation of concerns               | PRESENT | `controller/DonorController.java:22-30`, `service/DonorManagementService.java:23-38`, `persistence/adapter/JpaDonorRepositoryAdapter.java:15-20`                               | Controller → service → repository adapter responsibilities are clear.                                                                                                      |
| 3NF normalization                    | PRESENT | `db/migration/V1__init_blood_bank_schema.sql:1-31`, `V3__add_requests_and_issuances_schema.sql:1-24`                                                                           | Donor, blood-unit, request, and issuance facts are separated; no repeating groups or apparent transitive dependencies.                                                     |
| Constraints                          | PRESENT | V1/V3 migration files; `persistence/entity/*.java`                                                                                                                             | PK, FK, NOT NULL, UNIQUE, and CHECK constraints are present in SQL and mirrored with JPA columns.                                                                          |
| Indices                              | PRESENT | `V1__init_blood_bank_schema.sql:29-31`, `V3__add_requests_and_issuances_schema.sql:23-23`                                                                                      | Donor blood group, unit donor/FEFO columns, and request status/urgency indexes exist.                                                                                      |
| Clean JPA relationships              | PRESENT | `persistence/entity/DonorJpaEntity.java:49`, `BloodUnitJpaEntity.java:18-22`, `UnitIssuanceJpaEntity.java:15-20`, `BloodRequestJpaEntity.java:41`                              | LAZY relationships, `mappedBy`, and unique/foreign-key joins are present.                                                                                                  |
| Pagination & sorting                 | PARTIAL | `controller/DonorController.java:146-151`, `controller/BloodUnitController.java:34-49`, `persistence/jpa/SpringDataDonorRepository.java:12-13`                                 | `Pageable`/`Page` exists, but several endpoints manually filter and slice full in-memory lists rather than issuing database-paged queries.                                 |
| Constructor DI                       | PRESENT | `DonorController.java:30`, `IssuanceController.java:27`, `service/DonorManagementService.java:30-38`, `exception/GlobalRestExceptionHandler.java:25-27`                        | Dependencies are constructor-injected; no field `@Autowired` was found.                                                                                                    |
| Strict DTO separation                | PRESENT | `dto/*.java`, `controller/DonorController.java:46-47`, `controller/IssuanceController.java:39`                                                                                 | Controllers use request/response records and do not return JPA entities directly.                                                                                          |
| Validation                           | PRESENT | `dto/DonorRegistrationRequest.java:6-31`, `dto/HospitalBloodRequestCreateDto.java`, `validation/ValidBloodComponent.java`, `validation/BloodComponentValidator.java:8`         | `@Valid`, standard constraints, and a custom `@ValidBloodComponent` validator are present.                                                                                 |
| Global exception handling            | PRESENT | `exception/GlobalRestExceptionHandler.java:21-154`, `config/ApiErrorResponses.java:17-67`                                                                                      | `@RestControllerAdvice`, `@ExceptionHandler`, mapped statuses, and RFC 7807 `ProblemDetail` responses exist.                                                               |
| HTTP / HTTPS practices               | PARTIAL | `controller/*.java`, `config/OpenApiConfig.java:44-53`, `application*.properties`                                                                                              | Proper verbs and 201/Location/200/409 handling exist, but no server SSL, HTTPS redirect/TLS, authentication/authorization implementation, or DELETE endpoint was found.    |
| Swagger / OpenAPI                    | PRESENT | `pom.xml:38-41`, `config/OpenApiConfig.java:16-55`, `controller/*.java:24`                                                                                                     | Springdoc dependency, OpenAPI bean, Swagger UI path, tags, operations, responses, and schemas exist.                                                                       |
| `.gitignore` hygiene                 | PARTIAL | `.gitignore:1-25`                                                                                                                                                              | `target/`, `.idea/`, `.iml/.ipr/.iws`, and IDE outputs are ignored. There are no explicit `*.log`, `.env`, `.env.*`, or credential-file patterns.                          |
| Git branch / history / tracked files | PARTIAL | Git branch `main`, status clean, recent commit `b2d8369`                                                                                                                       | Working tree is clean and recent commit messages are feature-oriented. `application-postgres.properties` is tracked, and no feature branch or tag hygiene issue was found. |

## Detailed Gaps & Actionable Fixes

### 1. Encapsulation — PARTIAL
Public setters permit state changes outside domain methods. Preserve invariants by removing setters or restricting updates through named domain methods.

```java
public void setWeightKg(double weightKg) {
    updateContactAndWeight(weightKg, this.phone);
}
```

A stronger version is to remove `setAge`, `setWeightKg`, `setBloodGroup`, `setPhone`, and `setName` where no callers require them, keeping validation in `updateContactAndWeight` or constructor methods.

### 2. Pagination — PARTIAL
The `/page` endpoints and blood-unit endpoint currently fetch all records before slicing. Use Spring Data repository queries so pagination happens in PostgreSQL.

```java
Page<DonorJpaEntity> findByBloodGroupIgnoreCase(String bloodGroup, Pageable pageable);

@Query("""
 select u from BloodUnitJpaEntity u
 where (:bloodGroup is null or lower(u.bloodGroup) = lower(:bloodGroup))
 and (:status is null or lower(u.status) = lower(:status))
""")
Page<BloodUnitJpaEntity> findInventory(
    @Param("bloodGroup") String bloodGroup,
    @Param("status") String status,
    Pageable pageable);
```

Then return `Page<DonorEligibilityDto>` or `Page<DonorDonationDto>` from repository-backed service methods.

### 3. HTTP / HTTPS / security — MISSING
There is no Spring Security dependency or security filter chain, no TLS/SSL configuration, and the OpenAPI `bearerAuth` declaration does not prove authentication is implemented. The OpenAPI server also uses `http://localhost:8080` only.

```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=${SSL_KEY_STORE}
server.ssl.key-store-password=${SSL_KEY_STORE_PASSWORD}
server.ssl.key-store-type=PKCS12
```

```java
@Bean
SecurityFilterChain security(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
            .anyRequest().authenticated())
        .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
    return http.build();
}
```

Use HTTPS/TLS at the deployed reverse proxy or application, add authentication/authorization, and decide explicitly which operations require 204 No Content versus 200 OK. Add delete endpoints only when the domain supports them.

### 4. `.gitignore` — PARTIAL
Add local secret and log patterns:

```gitignore
.env
.env.*
*.log
logs/
*.keystore
*.jks
*.p12
application-local.properties
```

Do not add real database passwords to tracked properties. The malformed-looking `spring.datasource.******` line in `src/main/resources/application-postgres.properties:6` should be replaced with a valid environment-backed property such as `spring.datasource.password=${DB_PASSWORD}`.

### 5. Git hygiene — PARTIAL
The repository is clean on `main`. For stronger hygiene, use feature branches and conventional commit messages.

```bash
git switch -c feature/<short-name>
git add <files>
git commit -m "feat: describe the change"
git status --short --branch
git log -10 --pretty=format:"%h %an %ad %s" --date=short
git ls-files | findstr /R "target .idea .*\.iml .*\.log application-postgres"
```

## Git Hygiene Section

- **Branch:** `main`
- **Status:** clean when inspected
- **Recent commits:** `b2d8369`, `9ed27d0`, `528705e`, `8e7d2e7`, `5b6b461` show mostly feature-oriented or descriptive messages.
- **Tracked IDE/build findings:** No tracked `target/` or `.idea/` files were found; `application-postgres.properties` is tracked.
- **Missing ignore patterns:** `.env`, `.env.*`, `*.log`, `logs/`, key/trust stores, and local application configuration are not explicitly ignored.

Run these final checks:

```bash
git status --porcelain=v1
git diff --stat
git log -10 --pretty=format:'%h %ad %an %s' --date=short
git branch --show-current
git ls-files '*.env' '*.log' '.idea/**' 'target/**' '*.iml'
```
