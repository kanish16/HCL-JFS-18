# BackendTestingAndCodeQuality

A beginner-friendly Spring Boot REST API for registering students, storing marks, and calculating grades. The project demonstrates layered application design, bean validation, repository mocking, controller tests with MockMvc, JaCoCo coverage, and Checkstyle.

## Technologies

- Java 21 and Maven
- Spring Boot 3.4.5, Spring MVC, Spring Data JPA, and Bean Validation
- H2 in-memory database
- JUnit 5, Mockito, Spring Boot Test, and MockMvc
- JaCoCo 0.8.13 and Checkstyle 10.23.0

## Project structure

```text
src/
  main/
    java/com/training/backendtesting/
      BackendTestingAndCodeQualityApplication.java
      controller/StudentController.java
      dto/ApiError.java
      dto/StudentRequest.java
      dto/StudentResponse.java
      exception/GlobalExceptionHandler.java
      exception/StudentNotFoundException.java
      model/Student.java
      repository/StudentRepository.java
      service/GradeCalculator.java
      service/StudentService.java
    resources/application.properties
  test/
    java/com/training/backendtesting/
      controller/StudentControllerTest.java
      service/GradeCalculatorParameterizedTest.java
      service/GradeCalculatorTest.java
      service/StudentServiceTest.java
```

`controller` maps HTTP requests; `dto` defines validated input and API output; `model` and `repository` persist student data; `service` owns student operations and grade rules; `exception` translates application errors into HTTP responses. The tests separately cover grade logic, parameter boundaries, Mockito-based service behavior, and MVC request handling.

## Grade rules

| Marks | Grade |
|---|---|
| 90–100 | A+ |
| 75–89 | A |
| 50–74 | B |
| 0–49 | F |

Names must not be blank, and marks must be between 0 and 100 inclusive. H2 is in-memory; its contents are reset when the application stops.

## API endpoints

| Method | Path | Success response |
|---|---|---|
| `POST` | `/api/students` | `201 Created`, student representation |
| `GET` | `/api/students` | `200 OK`, array of students |
| `GET` | `/api/students/{id}` | `200 OK`, student representation |
| `GET` | `/api/students/{id}/grade` | `200 OK`, grade text |
| `DELETE` | `/api/students/{id}` | `204 No Content` |

Student representations contain `id`, `name`, `marks`, and `grade`. Validation failures return `400 Bad Request`; unknown student IDs return `404 Not Found`.

Example request body:

```json
{
  "name": "Asha",
  "marks": 84
}
```

## Run the application

From the project directory in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080/api/students`.

## Tests and quality checks

Run all tests:

```powershell
.\mvnw.cmd test
```

Run the clean build, tests, and Checkstyle verification:

```powershell
.\mvnw.cmd clean verify
```

Run Checkstyle on demand:

```powershell
.\mvnw.cmd checkstyle:check
```

Generate the JaCoCo report from test execution or existing execution data:

```powershell
.\mvnw.cmd test
.\mvnw.cmd jacoco:report
```

Open `target/site/jacoco/index.html` for the HTML coverage report. Maven test execution also writes `target/jacoco.exec`; JaCoCo reports instruction, line, branch, complexity, method, and class counters.

Coverage measures which instrumented code was executed by tests. It does not prove that assertions are sufficient, requirements are correct, edge cases are complete, or production behavior is defect-free. Checkstyle checks only the configured static rules; it is not a full bug, duplication, or security analyzer.

## Code quality configuration

`checkstyle.xml` enables naming checks, unused-import and wildcard-import checks, and a 120-character line limit. `QUALITY_REPORT.md` records the results from the executed test and Checkstyle runs and describes analyzer limitations.
