package com.example.booksapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "borrow_records")
public class BorrowRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Column(name = "borrower_name", nullable = false, length = 100)
    private String borrowerName;

    @Column(name = "borrowed_at", nullable = false)
    private Instant borrowedAt = Instant.now();

    protected BorrowRecordEntity() {}

    public BorrowRecordEntity(BookEntity book, String borrowerName) {
        this.book = book;
        this.borrowerName = borrowerName;
        this.borrowedAt = Instant.now();
    }

    public Long getId() { return id; }
    public BookEntity getBook() { return book; }
    public String getBorrowerName() { return borrowerName; }
    public Instant getBorrowedAt() { return borrowedAt; }
}