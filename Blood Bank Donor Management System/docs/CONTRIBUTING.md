# Contributing to Blood Bank Donor Management System

## Code Standards
- **Java Version:** Java 21
- **Style:** Google Java Style (enforced via `maven-checkstyle-plugin` in `pom.xml`)
- **Formatting:** Run IntelliJ `Ctrl + Alt + L` before committing; verify with `./mvnw checkstyle:check`.

## Testing & Coverage
- Run tests in PowerShell: `./mvnw test`
- All new features must include JUnit 5 + Mockito unit tests (and MockMvc tests for new endpoints).
- Service-layer line coverage must remain **≥ 70%** (enforced by JaCoCo).

## Pull Request Checklist
1. `./mvnw clean verify` passes (Checkstyle, tests, and JaCoCo coverage threshold).
2. No `blocker` or `critical` issues reported by static analysis.
3. PR description includes a concise summary (and before/after notes for refactors).