# Day 33: Spring Data JPA Relationships, Pagination, N+1 Fix & Transactions (`books-api`)

Extension of the **School Library Books REST API** built with **Spring Boot 3.4.1**, **Java 17+**, **MySQL 8.0**, **Spring Data JPA**, and **Flyway**, implementing bidirectional entity relationships, pagination/sorting, N+1 query elimination via `JOIN FETCH`, transactional rollback, and `@Version` optimistic locking.

---

## Features Implemented

1. **Bidirectional `Author ↔ Book` Relationship**
    * `AuthorEntity` defines `@OneToMany(mappedBy = "authorEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)`.
    * `BookEntity` holds the owning `@ManyToOne(fetch = FetchType.LAZY)` foreign key (`author_id`).
2. **Paginated & Sorted Listing**
    * `GET /api/v1/books/paged?page=0&size=5&sortBy=id&direction=asc` backed by `BookRepository.findAll(Pageable)`.
3. **N+1 Fix with `JOIN FETCH`**
    * `AuthorRepository.findAllWithBooks()` uses `LEFT JOIN FETCH a.books` to load all authors and their books in **1 SQL query** instead of `1 + N` queries.
    * Exposed via `GET /api/v1/authors/with-books`.
4. **Transactional Borrow Operation with Rollback**
    * `POST /api/v1/books/{id}/borrow` runs inside `@Transactional`: decrements `availableCopies` and inserts a `borrow_records` row.
    * When `simulateFailure: true` (or stock is `0`), an `IllegalStateException` is thrown, rolling back both the copy decrement and the borrow record and returning **`409 Conflict`**.
5. **Optimistic Locking (`@Version`)**
    * `BookEntity.version` is incremented automatically on every update (`WHERE id = ? AND version = ?`).
    * Concurrent/stale updates throw `ObjectOptimisticLockingFailureException`, mapped to **`409 Conflict`** in `GlobalExceptionHandler` and verified by `OptimisticLockDemoTest`.

---

## Flyway Migrations

* `V1__create_books_and_authors_schema.sql` — Creates `authors` and `books` tables.
* `V2__seed_initial_books_and_authors.sql` — Seeds initial authors and books.
* `V3__add_version_and_borrow_records.sql` — Adds `books.version` (`BIGINT NOT NULL DEFAULT 0`) and creates `borrow_records` with a foreign key to `books`.

---

## New Endpoints

| Method | Endpoint                     | Description                                                              | Success  | Error                           |
|:-------|:-----------------------------|:-------------------------------------------------------------------------|:---------|:--------------------------------|
| `GET`  | `/api/v1/books/paged`        | Paginated & sorted books (`?page=0&size=2&sortBy=title&direction=desc`)  | `200 OK` | `400 Bad Request`               |
| `GET`  | `/api/v1/authors/with-books` | Authors with their books loaded in 1 SQL `LEFT JOIN FETCH`               | `200 OK` | —                               |
| `POST` | `/api/v1/books/{id}/borrow`  | Transactionally borrow a book (supports `simulateFailure` rollback demo) | `200 OK` | `404 Not Found`, `409 Conflict` |

---

## How to Verify & Demo

### 1. Run the Application
```powershell
mvn clean spring-boot:run