package com.example.booksapi.model;
public record Book(
        Long id,
        String isbn,
        String title,
        String author,
        String category,
        int availableCopies
) {
}