package com.training.backendtesting.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRequest(
        @NotBlank(message = "Student name cannot be empty")
        String name,
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks cannot be negative")
        @Max(value = 100, message = "Marks cannot exceed 100")
        Integer marks) {
}
