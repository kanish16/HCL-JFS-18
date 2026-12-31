package com.example.booksapi.solid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MySqlBookStore implements BookStore {

    private static final Logger logger = LoggerFactory.getLogger(MySqlBookStore.class);

    @Override
    public void save(String isbn, String title) {
        logger.info("Book saved to MySQL store (simulated)");
    }
}
