# Quality Report

## Unit testing summary

`GradeCalculatorTest` covers a valid grade and rejects marks below and above the supported range. `StudentServiceTest` uses Mockito to exercise creation, list and ID retrieval, empty results, grade lookup, missing students, and delete behavior.

## Parameterized testing summary

`GradeCalculatorParameterizedTest` uses `@ParameterizedTest` with `@CsvSource` for all requested boundaries: 0, 49, 50, 74, 75, 90, and 100. Invalid marks -1 and 101 are covered in `GradeCalculatorTest`.

## Mockito testing summary

`StudentServiceTest` uses `@Mock`, `@InjectMocks`, stubbing, `Optional`, `verify`, and `never` to test service behavior without connecting to a database. Both successful and unsuccessful repository lookups are covered.

## MockMvc testing summary

`StudentControllerTest` runs as a `@WebMvcTest` with a mocked `StudentService`. It checks registration, list and ID retrieval, invalid request validation, missing students, grade retrieval, and successful/unsuccessful deletion, including expected status codes and JSON fields.

## Executed verification and coverage

Executed `.\mvnw.cmd clean verify` with Java 21. Result: **BUILD SUCCESS**; 27 tests across 5 test suites, with 0 failures, 0 errors, and 0 skipped. The JaCoCo HTML report was generated at `target/site/jacoco/index.html`.

| Metric       | Covered | Total | Coverage |
|--------------|--------:|------:|---------:|
| Instructions |     269 |   280 |   96.07% |
| Lines        |      66 |    69 |   95.65% |
| Branches     |      10 |    10 |  100.00% |
| Methods      |      33 |    35 |   94.29% |
| Classes      |      10 |    10 |  100.00% |

Coverage indicates execution of instrumented code, not that assertions comprehensively check behavior or that the requirements and implementation are defect-free. Three source lines were not exercised: the application `main` method (`BackendTestingAndCodeQualityApplication.java`) and the `IllegalArgumentException` response path (`GlobalExceptionHandler.java`). Testing the main bootstrap path is generally lower value than framework integration checks; an explicit test of that error response would improve coverage.

## Code-quality findings

Executed Checkstyle using the configured rules in `checkstyle.xml`; the result was **0 violations**.

| Severity      | Findings                                                                                                                                                                   |
|---------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Critical      | None found                                                                                                                                                                 |
| Major         | None found                                                                                                                                                                 |
| Minor         | None found                                                                                                                                                                 |
| Informational | Checkstyle found no violations in the configured naming, import, and line-length checks. The test run also emitted Mockito/JDK dynamic-agent warnings; tests still passed. |

The configured Checkstyle rules cover naming conventions, wildcard and unused imports, and line length. Checkstyle does not assess duplication, logic correctness, security, or test adequacy; this result must not be interpreted as a full static-analysis audit. No duplication, long-method, or other actionable code-quality finding was identified during this project-level review. Missing Javadocs are not currently a configured violation because no public-API Javadoc policy is enabled.

## Improvements

- Add a Checkstyle Javadoc policy if public type or method documentation is required by the team.
- Add a duplication/bug-oriented analyzer such as PMD or SpotBugs; the current Checkstyle rules do not provide those checks.
- Add a controller test for the `IllegalArgumentException` handler to exercise its remaining production error path.
- Configure Mockito as an explicit Java agent if eliminating its dynamic-agent warning or preparing for future JDK restrictions is desired.
- Add repository integration tests if persistence mappings or database behavior become more complex.
