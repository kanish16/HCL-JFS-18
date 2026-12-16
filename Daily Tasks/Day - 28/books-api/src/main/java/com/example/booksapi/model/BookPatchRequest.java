package com.example.booksapi.model;

import com.example.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(
        @Positive(message = "Author ID must be a positive number")
        Long authorId,

        @ValidIsbn
        String isbn,

        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        @Pattern(regexp = ".*\\S.*", message = "Title cannot be blank")
        String title,

        @Size(min = 2, max = 100, message = "Author name must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Author name cannot be blank")
        String author,

        @Size(min = 2, max = 60, message = "Category must be between 2 and 60 characters")
        @Pattern(regexp = ".*\\S.*", message = "Category cannot be blank")
        String category,

        @Min(value = 0, message = "Available copies cannot be negative")
        @Max(value = 1000, message = "Available copies cannot exceed 1000")
        Integer availableCopies
) {
}