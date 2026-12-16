package com.example.booksapi.model;

import jakarta.validation.constraints.Min;

public record BookPatchRequest(
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,

        @Min(value = 0, message = "Available copies cannot be negative")
        Integer availableCopies
) {
}