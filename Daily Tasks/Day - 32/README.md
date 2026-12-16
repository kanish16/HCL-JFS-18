# Day 32: Spring Data JPA, MySQL & Flyway Integration (`books-api`)

Persistence upgrade for the **School Library Books REST API**, replacing in-memory `ConcurrentHashMap` storage with **MySQL 8.0**, **Spring Data JPA**, and versioned **Flyway** database migrations so all book and author data persists across server restarts.

---

## Key Deliverables Implemented

1. **JPA Entities (`com.example.booksapi.entity`)**
    * `AuthorEntity` mapped to `authors` (`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`).
    * `BookEntity` mapped to `books` with a `@ManyToOne(fetch = FetchType.LAZY)` foreign key (`author_id`) to `AuthorEntity`, unique `isbn` constraint, and `available_copies` column.
2. **Spring Data JPA Repositories (`com.example.booksapi.repository`)**
    * `AuthorRepository`: Standard CRUD and sorting operations via `JpaRepository<AuthorEntity, Long>`.
    * `BookRepository`:
        * **Derived Queries:** `findByAuthorContainingIgnoreCase(String author)`, `findByTitleContainingIgnoreCase(String title)`, `findByAuthorEntityIdOrderByIdAsc(Long authorId)`, `existsByIsbn(String isbn)`, `existsByIsbnAndIdNot(String isbn, Long id)`.
        * **Custom JPQL `@Query`:** `searchBooks(...)` supporting optional multi-criteria filtering across `title`, `author`, `category`, and `available` stock in a single database query.
3. **Flyway Database Migrations (`src/main/resources/db/migration/`)**
    * `V1__create_books_and_authors_schema.sql`: Creates `authors` and `books` tables, `fk_books_author` foreign key (`ON DELETE SET NULL`), `chk_available_copies_non_negative` constraint, and indexes on `author` and `category`.
    * `V2__seed_initial_books_and_authors.sql`: Seeds 4 initial authors and 5 initial books once on initial database migration.
4. **Transactional Service Layer (`BookService`)**
    * Annotated with `@Transactional(readOnly = true)` at class level and `@Transactional` on write operations (`create`, `createBookForAuthor`, `update`, `patch`, `delete`).

---

## Project Files Added / Updated for Day 32

```text
books-api/
├── pom.xml                                                  # Added spring-boot-starter-data-jpa, mysql-connector-j, flyway-core, flyway-mysql
├── README.md
└── src/main/
    ├── java/com/example/booksapi/
    │   ├── entity/
    │   │   ├── AuthorEntity.java
    │   │   └── BookEntity.java
    │   ├── repository/
    │   │   ├── AuthorRepository.java
    │   │   └── BookRepository.java
    │   └── service/
    │       └── BookService.java
    └── resources/
        ├── application.yml                                  # MySQL datasource, ddl-auto: validate, Flyway config
        └── db/migration/
            ├── V1__create_books_and_authors_schema.sql
            └── V2__seed_initial_books_and_authors.sql