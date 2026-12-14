# Spring Boot Fundamentals

A Java 17 and Spring Boot 3.4.1 service demonstrating profile-specific configuration and Actuator endpoints.

## Run the application

From the project directory, start the development profile with the Conditions Evaluation Report enabled:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev -Dspring-boot.run.arguments=--debug
```

Start the production profile in the same way:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=prod -Dspring-boot.run.arguments=--debug
```

The dev profile listens on port `8081`; prod listens on port `8082`. The `--debug` application argument prints the auto-configuration Conditions Evaluation Report at startup.

## Verify

Use the port for the active profile to inspect the effective service configuration and Actuator endpoints:

| URL | Description |
| --- | --- |
| `http://localhost:8081/api/config` or `http://localhost:8082/api/config` | Active profiles and bound service settings |
| `http://localhost:8081/actuator` or `http://localhost:8082/actuator` | Actuator endpoint index |
| `http://localhost:8081/actuator/health` or `http://localhost:8082/actuator/health` | Health details |
| `http://localhost:8081/actuator/info` or `http://localhost:8082/actuator/info` | Application info |
| `http://localhost:8081/actuator/env` or `http://localhost:8082/actuator/env` | Environment properties |
| `http://localhost:8081/actuator/conditions` or `http://localhost:8082/actuator/conditions` | Auto-configuration conditions |

Run the test suite with:

```powershell
.\mvnw.cmd test
```
