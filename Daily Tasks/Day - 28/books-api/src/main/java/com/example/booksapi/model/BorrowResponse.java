package com.example.booksapi.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;


public record BorrowResponse(
        Long borrowRecordId,
        Long bookId,
        String bookTitle,
        String borrowerName,
        int remainingCopies,
        Long version
) {}