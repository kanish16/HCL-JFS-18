package com.example.booksapi;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HashGeneratorTest {

    @Test
    void generatedHashesMatchTheirInput() {
        var enc = new BCryptPasswordEncoder();
        assertTrue(enc.matches("user123", enc.encode("user123")));
        assertTrue(enc.matches("admin123", enc.encode("admin123")));
    }
}