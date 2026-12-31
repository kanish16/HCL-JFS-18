# Assignment 10 — SOLID and Design Patterns

## Single Responsibility Principle

`BookRegistrationServiceBad` handles three different reasons to change: book-data validation, persistence, and email notification. A validation rule change, storage change, or email-provider change would all require modifying the same class.

The refactoring gives each responsibility its own abstraction and implementation: `BookValidator` / `DefaultBookValidator`, `BookStore` / `MySqlBookStore`, and `NotificationSender` / `EmailNotificationSender`. `BookRegistrationService` coordinates those abstractions, while `LateFeeStrategy` keeps fee calculation interchangeable. The MySQL persistence and email implementations are intentionally simulations and log only generic events.

## Class diagram

```mermaid
classDiagram
    class BookRegistrationService {
        -BookValidator bookValidator
        -BookStore bookStore
        -NotificationSender notificationSender
        -LateFeeStrategy lateFeeStrategy
        +registerBook(String isbn, String title, String recipientRef)
        +computeLateFee(int overdueDays) double
    }

    class BookValidator {
        <<interface>>
        +validate(String isbn, String title)
    }
    class DefaultBookValidator
    class BookStore {
        <<interface>>
        +save(String isbn, String title)
    }
    class MySqlBookStore
    class NotificationSender {
        <<interface>>
        +sendRegistrationConfirmation(String recipientRef, String title)
    }
    class EmailNotificationSender
    class LateFeeStrategy {
        <<interface>>
        +calculateFee(int overdueDays) double
    }
    class StandardLateFeeStrategy
    class StudentLateFeeStrategy

    BookRegistrationService --> BookValidator
    BookRegistrationService --> BookStore
    BookRegistrationService --> NotificationSender
    BookRegistrationService --> LateFeeStrategy
    BookValidator <|.. DefaultBookValidator
    BookStore <|.. MySqlBookStore
    NotificationSender <|.. EmailNotificationSender
    LateFeeStrategy <|.. StandardLateFeeStrategy
    LateFeeStrategy <|.. StudentLateFeeStrategy
```

## Pattern use cases in books-api

- **Factory:** `SecurityConfig.authenticationManager(AuthenticationConfiguration)` obtains an `AuthenticationManager` from Spring Security's configuration factory rather than constructing its implementation directly.
- **Adapter:** `BookService` converts persistence-layer `BookEntity` objects into API-facing `Book` records through `toBookDto`, adapting between the database and response models.
- **Repository:** `BookRepository` extends Spring Data JPA's `JpaRepository` to provide the persistence boundary and query operations used by `BookService`.
- **Builder:** `JwtService.generateAccessToken` uses `Jwts.builder()` to assemble a JWT through a fluent builder API before producing the compact token.

## Design rationale

A pattern is useful when it addresses a real source of complexity, such as changing algorithms, isolating persistence, or adapting incompatible models. Introducing one without that need adds abstractions and indirection, increases the number of concepts developers must understand, and can make routine changes harder to trace and maintain.
