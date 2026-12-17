# Concepts Guide

A quick interview/exam revision guide based only on concepts implemented in this project.

## 1. Encapsulation

**What it is:** Encapsulation keeps fields private and exposes only validated operations that are allowed to change domain state.

**Where it is implemented:** `src/main/java/com/bloodbank/bloodbankdonormanagementsystem/model/Donor.java:9-151`, class `Donor`, especially `validateEligibilityForDonation()` and `updateContactAndWeight()`.

**Key code snippet:**
```java
private String phone;

public void updateContactAndWeight(double newWeightKg, String newPhone) {
    if (newWeightKg < BloodBankConstants.MIN_DONOR_WEIGHT_KG) {
        throw new IllegalArgumentException("Donor weight must be at least 50.0 kg");
    }
    this.weightKg = newWeightKg;
    this.phone = newPhone.trim();
}
```

**Why it matters:** It protects business invariants and makes the entity responsible for valid changes.

## 2. Abstraction and polymorphism

**What it is:** An interface describes behavior without implementation details; interchangeable classes implement that behavior.

**Where it is implemented:** `src/main/java/.../repository/CrudRepository.java:13-24`, `src/main/java/.../strategy/CompatibilityStrategy.java:7-45`, and the Spring Data/JPA adapters.

**Key code snippet:**
```java
public interface CrudRepository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
}
```

**Why it matters:** Services depend on contracts, so in-memory and PostgreSQL implementations can be swapped without changing controller or service logic.

## 3. Inheritance and composition

**What it is:** Inheritance shares common behavior through a base type, while composition combines separate objects as parts of a design.

**Where it is implemented:** `model/BaseEntity.java:5-33`, `model/Donor.java:9`, `model/AppUser.java:5`, `model/AdminUser.java:3`, and `model/StaffUser.java:3`.

**Key code snippet:**
```java
public abstract class BaseEntity {
    private final String id;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

public class Donor extends BaseEntity { }
```

**Why it matters:** Shared identity/audit structure is reused instead of copied into every domain class.

## 4. Separation of concerns

**What it is:** Each layer performs a separate responsibility: API, business rules, repository access, and persistence.

**Where it is implemented:** `controller/DonorController.java:22-151`, `service/DonorManagementService.java:23-224`, `persistence/adapter/JpaDonorRepositoryAdapter.java:15-68`, and `persistence/jpa/SpringDataDonorRepository.java:10-15`.

**Key code snippet:**
```java
@RestController
public class DonorController {
    private final DonorManagementService donorManagementService;
}

@Service
public class DonorManagementService { }
```

**Why it matters:** It improves maintainability, testability, and makes each layer replaceable.

## 5. 3NF database normalization

**What it is:** Third normal form separates entities and attributes so facts are stored once and do not depend on unrelated non-key fields.

**Where it is implemented:** `src/main/resources/db/migration/V1__init_blood_bank_schema.sql:1-31` and `V3__add_requests_and_issuances_schema.sql:1-24`.

**Key code snippet:**
```sql
CREATE TABLE IF NOT EXISTS blood_units (
    barcode VARCHAR(20) PRIMARY KEY,
    donor_id VARCHAR(20) NOT NULL REFERENCES donors(donor_id) ON DELETE RESTRICT,
    blood_group VARCHAR(5) NOT NULL
);
```

**Why it matters:** Normalized tables reduce duplicate data and inconsistent updates.

## 6. Database constraints

**What it is:** Constraints enforce data validity and relationships inside the database, not only in Java.

**Where it is implemented:** V1 lines 1-31 and V3 lines 1-20; JPA annotations in `persistence/entity/DonorJpaEntity.java:11-49`.

**Key code snippet:**
```sql
phone VARCHAR(15) NOT NULL UNIQUE,
age INT NOT NULL CHECK (age BETWEEN 18 AND 65)
```

**Why it matters:** Database constraints remain effective even when data is inserted outside the application API.

## 7. Database indices

**What it is:** An index is a lookup structure that helps queries find or sort rows faster.

**Where it is implemented:** `db/migration/V1__init_blood_bank_schema.sql:29-31` and `V3__add_requests_and_issuances_schema.sql:23`.

**Key code snippet:**
```sql
CREATE INDEX IF NOT EXISTS idx_blood_units_fefo
ON blood_units (blood_group, component_type, status, expiry_date);
```

**Why it matters:** The index supports blood inventory filtering and FEFO expiry queries.

## 8. Clean JPA relationships

**What it is:** JPA annotations map object relationships to foreign keys and control loading behavior.

**Where it is implemented:** `persistence/entity/DonorJpaEntity.java:49`, `BloodUnitJpaEntity.java:18-22`, `UnitIssuanceJpaEntity.java:15-20`, and `BloodRequestJpaEntity.java:41`.

**Key code snippet:**
```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "donor_id", nullable = false)
private DonorJpaEntity donor;

@OneToMany(mappedBy = "donor", fetch = FetchType.LAZY)
private List<BloodUnitJpaEntity> donatedUnits;
```

**Why it matters:** LAZY loading avoids unnecessary data access, while mappedBy and join columns keep relationships consistent.

## 9. Pagination and sorting

**What it is:** Pageable asks the application for a page number and size, with sort directions for ordered results.

**Where it is implemented:** `controller/DonorController.java:146-151`, `controller/BloodUnitController.java:34-49`, `persistence/jpa/SpringDataDonorRepository.java:12-13`, and `service/DonorManagementService.java:200-217`.

**Key code snippet:**
```java
@GetMapping("/page")
public ResponseEntity<Page<DonorEligibilityDto>> listDonorsPaged(
    @PageableDefault(size = 10, sort = "donorId") Pageable pageable) {
    return ResponseEntity.ok(donorManagementService.findDonorsPage(..., pageable));
}
```

**Why it matters:** It limits returned data and provides stable sorting for API clients.

## 10. Constructor dependency injection

**What it is:** Required dependencies are passed into a constructor and stored as final fields instead of injected into fields.

**Where it is implemented:** `controller/DonorController.java:28-31`, `controller/IssuanceController.java:27-29`, `service/DonorManagementService.java:30-38`, and `exception/GlobalRestExceptionHandler.java:25-27`.

**Key code snippet:**
```java
private final DonorManagementService donorManagementService;

public DonorController(DonorManagementService donorManagementService) {
    this.donorManagementService = Objects.requireNonNull(donorManagementService);
}
```

**Why it matters:** Constructor DI makes dependencies explicit, immutable, and easy to mock in tests.

## 11. Strict DTO separation

**What it is:** Request and response DTOs define API payloads separately from database entities and domain objects.

**Where it is implemented:** `dto/DonorRegistrationRequest.java:6-31`, `dto/DonorEligibilityDto.java:8-28`, and `controller/DonorController.java:46-52`.

**Key code snippet:**
```java
public ResponseEntity<DonorEligibilityDto> registerDonor(
        @Valid @RequestBody DonorRegistrationRequest request) {
    DonorEligibilityDto created = donorManagementService.registerDonor(request);
    return ResponseEntity.created(location).body(created);
}
```

**Why it matters:** DTOs prevent internal entities from leaking through APIs and allow API shapes to evolve safely.

## 12. Validation and custom validators

**What it is:** Jakarta constraints validate DTO fields, and `@Valid` triggers those checks before controller methods run.

**Where it is implemented:** `dto/DonorRegistrationRequest.java:9-31`, `dto/HospitalBloodRequestCreateDto.java:7-25`, `validation/ValidBloodComponent.java:10-21`, and `validation/BloodComponentValidator.java:8-25`.

**Key code snippet:**
```java
@NotBlank(message = "Full name is required")
@Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
String fullName,

@ValidBloodComponent(allowWholeBlood = true)
String componentType
```

**Why it matters:** Validation rejects bad input at the boundary and centralizes reusable field rules.

## 13. Global exception handling

**What it is:** A central advice class converts exceptions into consistent HTTP error responses.

**Where it is implemented:** `exception/GlobalRestExceptionHandler.java:21-154`, class `GlobalRestExceptionHandler`, and `config/ApiErrorResponses.java:17-67`.

**Key code snippet:**
```java
@RestControllerAdvice
public class GlobalRestExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex,
                                       HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found",
                            ex.getMessage(), ".../not-found", request);
    }
}
```

**Why it matters:** Clients receive predictable RFC 7807 JSON and the application does not repeat error handling in every controller.

## 14. HTTP status and Location headers

**What it is:** REST methods use HTTP verbs and status codes that describe whether requests succeeded or failed.

**Where it is implemented:** `controller/DonorController.java:34-52`, `controller/IssuanceController.java:31-45`, and `exception/GlobalRestExceptionHandler.java:91-145`.

**Key code snippet:**
```java
@PostMapping
public ResponseEntity<DonorEligibilityDto> registerDonor(...) {
    return ResponseEntity.created(location).body(created);
}
```

**Why it matters:** 201 plus Location tells clients that a resource was created and where it can be retrieved.

## 15. Swagger / OpenAPI

**What it is:** OpenAPI describes endpoints, payloads, responses, tags, and authentication for generated documentation.

**Where it is implemented:** `pom.xml:38-41`, `config/OpenApiConfig.java:16-55`, `controller/DonorController.java:24-24`, and `dto/DonorRegistrationRequest.java:6-31`.

**Key code snippet:**
```java
@Bean
public OpenAPI bloodBankOpenAPI() {
    return new OpenAPI().info(new Info().title(...).version("v1.0.0"));
}
```

**Why it matters:** Swagger UI gives developers and reviewers an executable API contract.
