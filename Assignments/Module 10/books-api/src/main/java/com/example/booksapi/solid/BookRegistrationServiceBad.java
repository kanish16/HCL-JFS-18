package com.example.booksapi.solid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookRegistrationServiceBad {

    private static final Logger logger = LoggerFactory.getLogger(BookRegistrationServiceBad.class);

    public void registerBook(String isbn, String title, String recipientRef) {
        // Responsibility 1: validate book data.
        if (isbn == null || isbn.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("ISBN and title must not be blank");
        }

        // Responsibility 2: persist the book (simulated).
        logger.info("Book registration persisted (simulated)");

        // Responsibility 3: send an email notification (simulated).
        logger.info("Book registration email sent (simulated)");
    }
}
