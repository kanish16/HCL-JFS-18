package com.example.booksapi.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record BorrowRequest(
        @NotBlank(message = "Borrower name is required")
        String borrowerName,
        boolean simulateFailure // Set true to trigger rollback demo
) {}