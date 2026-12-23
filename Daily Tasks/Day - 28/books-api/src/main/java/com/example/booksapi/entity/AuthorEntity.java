package com.example.booksapi.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
public class AuthorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 80)
    private String country;

    @OneToMany(mappedBy = "authorEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BookEntity> books = new ArrayList<>();

    protected AuthorEntity() {}

    public AuthorEntity(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public void addBook(BookEntity book) {
        books.add(book);
        book.setAuthorEntity(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public List<BookEntity> getBooks() { return books; }
}