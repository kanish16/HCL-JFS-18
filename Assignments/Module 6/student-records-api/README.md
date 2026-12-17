# Student Records Management API

A Java 17 / Spring Boot 3.4.1 REST API for managing student records. The application uses a layered architecture:

`Controller -> Service -> Repository -> Entity -> MySQL`

Flyway creates and seeds the schema at startup; Hibernate validates it against the entities.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/students` | List students; optionally filter with `?department=CSE` |
| GET | `/api/v1/students/{id}` | Get one student |
| POST | `/api/v1/students` | Create a student |
| PUT | `/api/v1/students/{id}` | Replace a student's fields |
| PATCH | `/api/v1/students/{id}` | Partially update a student |
| DELETE | `/api/v1/students/{id}` | Delete a student |

Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## Setup and run

1. Install Java 17, Maven, and MySQL 8. Create a MySQL user/password with permission to create the `student_records_db` database.
2. Set `spring.datasource.password` in `src/main/resources/application.yml` to your local MySQL password (the checked-in value is a placeholder).
3. Start MySQL, then run:

```shell
mvn spring-boot:run
```

Flyway creates `students` and inserts four sample records at first startup.

## Request examples

Set a base URL for the examples:

```shell
BASE=http://localhost:8080/api/v1/students
```

**200 OK — list students**

```shell
curl -i "$BASE?department=CSE"
```

**201 Created — create a student** (response includes a `Location` header)

```shell
curl -i -X POST "$BASE" -H "Content-Type: application/json" \
  -d '{"rollNumber":"CSE2024999","fullName":"Nina Shah","email":"nina.shah@example.com","department":"CSE","semester":4,"cgpa":8.6}'
```

**204 No Content — delete a student**

```shell
curl -i -X DELETE "$BASE/5"
```

**400 Bad Request — invalid field values**

```shell
curl -i -X POST "$BASE" -H "Content-Type: application/json" \
  -d '{"rollNumber":"bad","fullName":"","email":"not-an-email","department":"CSE","semester":9,"cgpa":11}'
```

**404 Not Found — unknown student**

```shell
curl -i "$BASE/999999"
```

**409 Conflict — duplicate roll number or email**

```shell
curl -i -X POST "$BASE" -H "Content-Type: application/json" \
  -d '{"rollNumber":"CSE2024001","fullName":"Duplicate Example","email":"duplicate@example.com","department":"CSE","semester":2,"cgpa":7.5}'
```

The same HTTP requests can be sent in Postman using the URLs and JSON bodies above.
