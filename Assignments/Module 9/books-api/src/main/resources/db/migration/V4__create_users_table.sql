CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Seeded with BCrypt hashes:
-- user  / user123  -> ROLE_USER
-- admin / admin123 -> ROLE_ADMIN
INSERT INTO users (username, password, role, enabled) VALUES
                                                          ('user',  '$2a$10$nXQqR1kwHiwqVD7//iLGLe/gxyM5t/ZfMz5vgf2zMwO40AxiQy4pm', 'ROLE_USER',  TRUE),
                                                          ('admin', '$2a$10$FkeN7j.P0vJfMaH0R5UHtOsEHhAiQAea9XN3jfzUHaXsxkebwdWLq', 'ROLE_ADMIN', TRUE);