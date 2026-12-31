package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Optional fields to partially update a student record.")
public record StudentPatchRequest(
        @Schema(description = "Updated full name.", example = "Aarav K. Sharma")
        @Pattern(regexp = ".*\\S.*")
        @Size(min = 2, max = 100)
        String fullName,

        @Schema(description = "Updated email address.", example = "aarav.k.sharma@example.com")
        @Pattern(regexp = ".*\\S.*")
        @Email
        String email,

        @Schema(description = "Updated department.", example = "CSE")
        @Pattern(regexp = ".*\\S.*")
        @Size(min = 2, max = 50)
        String department,

        @Schema(description = "Updated semester, from 1 through 8.", example = "5")
        @Min(1)
        @Max(8)
        Integer semester,

        @Schema(description = "Updated CGPA, from 0.0 through 10.0.", example = "8.9")
        @DecimalMin("0.0")
        @DecimalMax("10.0")
        Double cgpa,

        @Schema(description = "Whether the student record is active.", example = "true")
        Boolean active
) {
}
