# Schema diagram

```mermaid
erDiagram
    Student ||--o{ Enrollment : registers
    Course ||--o{ Enrollment : includes

    Student {
        INTEGER student_id PK
        TEXT first_name
        TEXT last_name
        TEXT date_of_birth
    }

    Course {
        INTEGER course_id PK
        TEXT course_code UK
        TEXT course_name
        INTEGER credits
    }

    Enrollment {
        INTEGER enrollment_id PK
        INTEGER student_id FK
        INTEGER course_id FK
        TEXT enrollment_date
        REAL grade
    }
```

`Enrollment.student_id` references `Student.student_id`, and
`Enrollment.course_id` references `Course.course_id`. The pair
(`student_id`, `course_id`) is unique.
