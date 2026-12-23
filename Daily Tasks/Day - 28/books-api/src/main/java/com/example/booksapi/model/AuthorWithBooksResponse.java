package com.example.booksapi.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;


public record AuthorWithBooksResponse(
        Long id,
        String name,
        String country,
        List<Book> books
) {}