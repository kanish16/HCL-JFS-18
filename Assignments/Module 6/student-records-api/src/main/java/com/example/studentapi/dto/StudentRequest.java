package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Fields required to create or replace a student record.")
public record StudentRequest(
        @Schema(description = "Unique student roll number.", example = "CSE2024001")
        @NotBlank
        @Pattern(regexp = "^[A-Z]{2,4}[0-9]{4,7}$")
        String rollNumber,

        @Schema(description = "Student's full name.", example = "Aarav Sharma")
        @NotBlank
        @Size(min = 2, max = 100)
        String fullName,

        @Schema(description = "Unique student email address.", example = "aarav.sharma@example.com")
        @NotBlank
        @Email
        String email,

        @Schema(description = "Academic department.", example = "CSE")
        @NotBlank
        @Size(min = 2, max = 50)
        String department,

        @Schema(description = "Current semester, from 1 through 8.", example = "4")
        @NotNull
        @Min(1)
        @Max(8)
        Integer semester,

        @Schema(description = "Cumulative grade point average, from 0.0 through 10.0.", example = "8.7")
        @NotNull
        @DecimalMin("0.0")
        @DecimalMax("10.0")
        Double cgpa
) {
}
