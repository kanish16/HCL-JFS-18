package com.example.booksapi;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class HashGeneratorTest {

    @Test
    void generateHashes() {
        var enc = new BCryptPasswordEncoder();
        System.out.println("user123:  " + enc.encode("user123"));
        System.out.println("admin123: " + enc.encode("admin123"));
    }
}