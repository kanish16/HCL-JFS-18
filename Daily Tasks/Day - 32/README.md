\# Day 32: Spring Data JPA, MySQL \& Flyway Integration (`books-api`)



Persistence upgrade for the \*\*School Library Books REST API\*\*, replacing in-memory `ConcurrentHashMap` storage with \*\*MySQL 8.0\*\*, \*\*Spring Data JPA\*\*, and versioned \*\*Flyway\*\* database migrations so all book and author data persists across server restarts.



\---



\## Key Deliverables Implemented



1\. \*\*JPA Entities (`com.example.booksapi.entity`)\*\*

&#x20;  \* `AuthorEntity` mapped to `authors` (`@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`).

&#x20;  \* `BookEntity` mapped to `books` with a `@ManyToOne(fetch = FetchType.LAZY)` foreign key (`author\_id`) to `AuthorEntity`, unique `isbn` constraint, and `available\_copies` column.

2\. \*\*Spring Data JPA Repositories (`com.example.booksapi.repository`)\*\*

&#x20;  \* `AuthorRepository`: Standard CRUD and sorting operations via `JpaRepository<AuthorEntity, Long>`.

&#x20;  \* `BookRepository`:

&#x20;    \* \*\*Derived Queries:\*\* `findByAuthorContainingIgnoreCase(String author)`, `findByTitleContainingIgnoreCase(String title)`, `findByAuthorEntityIdOrderByIdAsc(Long authorId)`, `existsByIsbn(String isbn)`, `existsByIsbnAndIdNot(String isbn, Long id)`.

&#x20;    \* \*\*Custom JPQL `@Query`:\*\* `searchBooks(...)` supporting optional multi-criteria filtering across `title`, `author`, `category`, and `available` stock in a single database query.

3\. \*\*Flyway Database Migrations (`src/main/resources/db/migration/`)\*\*

&#x20;  \* `V1\_\_create\_books\_and\_authors\_schema.sql`: Creates `authors` and `books` tables, `fk\_books\_author` foreign key (`ON DELETE SET NULL`), `chk\_available\_copies\_non\_negative` constraint, and indexes on `author` and `category`.

&#x20;  \* `V2\_\_seed\_initial\_books\_and\_authors.sql`: Seeds 4 initial authors and 5 initial books once on initial database migration.

4\. \*\*Transactional Service Layer (`BookService`)\*\*

&#x20;  \* Annotated with `@Transactional(readOnly = true)` at class level and `@Transactional` on write operations (`create`, `createBookForAuthor`, `update`, `patch`, `delete`).



\---



\## Project Files Added / Updated for Day 32



```text

books-api/

├── pom.xml                                                  # Added spring-boot-starter-data-jpa, mysql-connector-j, flyway-core, flyway-mysql

├── README.md

└── src/main/

&#x20;   ├── java/com/example/booksapi/

&#x20;   │   ├── entity/

&#x20;   │   │   ├── AuthorEntity.java

&#x20;   │   │   └── BookEntity.java

&#x20;   │   ├── repository/

&#x20;   │   │   ├── AuthorRepository.java

&#x20;   │   │   └── BookRepository.java

&#x20;   │   └── service/

&#x20;   │       └── BookService.java

&#x20;   └── resources/

&#x20;       ├── application.yml                                  # MySQL datasource, ddl-auto: validate, Flyway config

&#x20;       └── db/migration/

&#x20;           ├── V1\_\_create\_books\_and\_authors\_schema.sql

&#x20;           └── V2\_\_seed\_initial\_books\_and\_authors.sql

