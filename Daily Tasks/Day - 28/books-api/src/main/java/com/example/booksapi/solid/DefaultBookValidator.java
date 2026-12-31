package com.example.booksapi.solid;

public class DefaultBookValidator implements BookValidator {

    @Override
    public void validate(String isbn, String title) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
    }
}
