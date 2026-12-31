# Production Monitoring Checklist — `books-api`

**Service:** School Library Books REST API (`books-api`)  
**Stack:** Spring Boot 3.4.1, Java 21, MySQL 8.0 (`HikariPool-1`), Flyway, Spring Security, JWT (JJWT 0.12.6), SLF4J / Logback

---

## Availability

- [ ] Probe `/actuator/health` when Spring Boot Actuator is enabled, or configure an authenticated uptime probe against `GET /api/v1/books` on port `8080`.
- [ ] Alert on failed health checks, sustained probe latency, and unexpected restarts; verify probes run from outside the application host.
- [ ] Verify MySQL 8.0 connectivity and connection acquisition (`HikariPool-1`), and monitor any configured dependency health checks.
- [ ] Confirm health endpoints do not expose environment details, database credentials, `jwt.secret`, or internal dependency metadata publicly.

## Latency

- [ ] Track request latency by route (`GET /api/v1/books`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/books/{id}/borrow`) and status at p50, p95, and p99; alert when p95 exceeds the service objective (for example, 1 second for 5 minutes).
- [ ] Identify and review MySQL queries taking longer than 500 ms; investigate repeated slow queries, N+1 fetches, and missing indexes.
- [ ] Define request and database timeout budgets (for example, a 3-second request budget with MySQL queries limited to 1 second) and ensure downstream timeouts fit within them.
- [ ] Break down latency by application processing, JWT filter verification, and MySQL database access time.

## Errors

- [ ] Track `4xx` and `5xx` rates separately and alert on sustained `5xx` increases.
- [x] Log and alert on unusual increases in `401` and `403` responses (e.g., `WARN` logs with `reason=invalid_or_tampered` or expired JWTs); review only sanitized route, status, and reason fields—never passwords, BCrypt hashes, `Authorization` headers, or bearer/refresh tokens.
- [x] Log `400 Bad Request` validation failures as `WARN` with safe metadata only (e.g., `method`, `path`, `status`, `fieldCount`), never raw request payloads.
- [ ] Monitor transactional rollback and optimistic-lock conflict counts (`409 Conflict`, such as concurrent `POST /api/v1/books/{id}/borrow`) to identify contention and failed operations.
- [x] Correlate application events using `[correlationId=%X{correlationId}]` (propagated from the `X-Correlation-Id` request header or auto-generated UUID) while keeping credentials, tokens, request bodies, and personal data out of logs.

## Resource Use

- [ ] Monitor JVM heap occupancy, allocation, garbage-collection frequency, and pause duration; alert before sustained heap pressure or long GC pauses affect latency.
- [ ] Track CPU utilization and saturation, including throttling or host-level contention.
- [ ] Monitor HikariCP (`HikariPool-1`) active, idle, and pending connections alongside configured maximum pool size and connection acquisition timeouts.
- [ ] Track filesystem capacity and ensure application logs have retention, rotation, and disk-space alerts.
- [ ] Verify log shipping preserves the `books-api` log format (`timestamp`, `level`, `[thread]`, `[correlationId=...]`, logger name, message), and apply access controls and retention limits.