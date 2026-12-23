# Library Members REST API (`library-members-api`)

**Day 34 — AI-Assisted Spring Boot Development & Code Review**

A standalone **Spring Boot 3.4.1** RESTful CRUD service for managing library members, built with **Java 21** (target 17+), **Spring Data JPA**, **MySQL 8.0**, **Flyway**, **Bean Validation**, RFC 7807 **`ProblemDetail`** error handling, and **OpenAPI 3 / Swagger UI**. Initially scaffolded with GitHub Copilot and then audited and refactored against an 8-point REST & Validation checklist (documented in `AI-REVIEW-LOG.md`).

---

## Tech Stack

* **Language & Framework:** Java 17+ (tested on Java 21.0.6) / Spring Boot 3.4.1
* **Web & Validation:** Spring Web, Jakarta Bean Validation (`@Valid`)
* **Persistence & Migrations:** Spring Data JPA (Hibernate), MySQL 8.0 (`mysql-connector-j`), Flyway (`flyway-core`, `flyway-mysql`)
* **Error Handling:** Global `@RestControllerAdvice` returning RFC 7807 `ProblemDetail`
* **API Documentation:** Springdoc OpenAPI 2.8.5 (Swagger UI)

---

## Project Structure

```text
library-members-api/
├── pom.xml
├── AI-REVIEW-LOG.md
├── README.md
└── src/main/
    ├── java/com/example/membersapi/
    │   ├── MemberApiApplication.java
    │   ├── config/
    │   │   └── OpenApiConfig.java
    │   ├── controller/
    │   │   └── MemberController.java
    │   ├── dto/
    │   │   ├── MemberPatchRequest.java
    │   │   ├── MemberRequest.java
    │   │   └── MemberResponse.java
    │   ├── entity/
    │   │   └── MemberEntity.java
    │   ├── exception/
    │   │   ├── DuplicateEmailException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── MemberNotFoundException.java
    │   ├── repository/
    │   │   └── MemberRepository.java
    │   └── service/
    │       └── MemberService.java
    └── resources/
        ├── application.yml
        └── db/migration/
            └── V1__create_members_table.sql