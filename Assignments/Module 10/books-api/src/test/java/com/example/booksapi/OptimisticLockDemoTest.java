package com.example.booksapi;

import com.example.booksapi.entity.BookEntity;
import com.example.booksapi.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class OptimisticLockDemoTest {

    @Autowired
    BookRepository bookRepository;

    @Test
    void shouldThrowOptimisticLockOnStaleVersion() {
        // Simulate two users reading the same row at version 0
        BookEntity user1 = bookRepository.findById(1L).orElseThrow();
        BookEntity user2 = bookRepository.findById(1L).orElseThrow();

        user1.setAvailableCopies(user1.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(user1); // Succeeds -> version becomes 1

        user2.setAvailableCopies(user2.getAvailableCopies() - 1);
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> bookRepository.saveAndFlush(user2)); // Fails -> stale version 0
    }
}