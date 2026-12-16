package com.example.booksapi.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "book")
public record Book(
        Long id,
        Long authorId,
        String isbn,
        String title,
        String author,
        String category,
        int availableCopies
) {
}