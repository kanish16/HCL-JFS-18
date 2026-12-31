package com.example.jwtsecurity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.jwtsecurity.dto.AuthResponse;
import com.example.jwtsecurity.model.Role;
import com.example.jwtsecurity.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:jwt-security;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
                "app.jwt.expiration-ms=60000",
                "app.admin.username=test-admin",
                "app.admin.password=TestAdminPass123!"
        })
class JwtSecurityIntegrationTest {

    private static final String TEST_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Test
    void authenticatesAndEnforcesStudentAndAdminRoles() {
        assertEquals(HttpStatus.OK, get("/api/auth/health", null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, get("/api/student/profile", null).getStatusCode());

        ResponseEntity<String> registered = restTemplate.postForEntity(
                url("/api/auth/register"),
                Map.of("username", "test-student", "password", "TestStudentPass123!"),
                String.class);
        assertEquals(HttpStatus.CREATED, registered.getStatusCode());
        var storedStudent = userRepository.findByUsername("test-student").orElseThrow();
        assertEquals(Role.STUDENT, storedStudent.getRole());
        assertNotEquals("TestStudentPass123!", storedStudent.getPassword());
        assertTrue(storedStudent.getPassword().startsWith("$2"));

        String studentToken = login("test-student", "TestStudentPass123!");
        assertEquals(HttpStatus.UNAUTHORIZED, restTemplate.postForEntity(
                url("/api/auth/login"),
                Map.of("username", "test-student", "password", "WrongPassword123!"),
                String.class).getStatusCode());
        assertEquals(HttpStatus.OK, get("/api/student/profile", studentToken).getStatusCode());
        assertEquals(HttpStatus.OK, get("/api/student/dashboard", studentToken).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, get("/api/admin/dashboard", studentToken).getStatusCode());

        String adminToken = login("test-admin", "TestAdminPass123!");
        assertEquals(HttpStatus.OK, get("/api/admin/dashboard", adminToken).getStatusCode());
        assertEquals(HttpStatus.OK, get("/api/student/profile", adminToken).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, get("/api/student/dashboard", adminToken).getStatusCode());

        String invalidToken = studentToken.substring(0, studentToken.length() - 1)
                + (studentToken.endsWith("a") ? "b" : "a");
        assertEquals(HttpStatus.UNAUTHORIZED, get("/api/student/profile", invalidToken).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, get("/api/student/profile", expiredToken()).getStatusCode());
    }

    private String login(String username, String password) {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                url("/api/auth/login"),
                Map.of("username", username, "password", password),
                AuthResponse.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Bearer", response.getBody().tokenType());
        return response.getBody().accessToken();
    }

    private ResponseEntity<String> get(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return restTemplate.exchange(
                url(path), HttpMethod.GET, new HttpEntity<>(headers), String.class);
    }

    private String expiredToken() {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject("test-student")
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)))
                .compact();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
