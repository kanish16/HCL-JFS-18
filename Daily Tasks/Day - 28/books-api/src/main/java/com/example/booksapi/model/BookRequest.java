package com.example.booksapi.model;

import com.example.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @Positive(message = "Author ID must be a positive number")
        Long authorId,

        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        String title,

        @NotBlank(message = "Author name is required")
        @Size(min = 2, max = 100, message = "Author name must be between 2 and 100 characters")
        String author,

        @NotBlank(message = "Category is required")
        @Size(min = 2, max = 60, message = "Category must be between 2 and 60 characters")
        String category,

        @NotNull(message = "Available copies is required")
        @Min(value = 0, message = "Available copies cannot be negative")
        @Max(value = 1000, message = "Available copies cannot exceed 1000")
        Integer availableCopies
) {
}