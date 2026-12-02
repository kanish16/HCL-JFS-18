
# College Registration - ER Diagram

```mermaid
erDiagram
    STUDENT ||--o{ REGISTRATION : makes
    COURSE ||--o{ REGISTRATION : contains
    FACULTY ||--o{ COURSE : teaches

    STUDENT {
        varchar student_id PK
        varchar student_name
    }

    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
    }

    COURSE {
        varchar course_id PK
        varchar course_name
        varchar faculty_id FK
        decimal fee
    }

    REGISTRATION {
        varchar student_id PK, FK
        varchar course_id PK, FK
    }
```
