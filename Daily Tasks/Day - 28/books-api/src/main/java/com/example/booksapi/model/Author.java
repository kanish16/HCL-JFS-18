package com.example.booksapi.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "author")
public record Author(
        Long id,
        String name,
        String country
) {
}