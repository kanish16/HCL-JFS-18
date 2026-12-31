package com.example.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student record returned by the API.")
public record StudentResponse(
        @Schema(description = "Database identifier.", example = "1")
        Long id,
        @Schema(description = "Unique student roll number.", example = "CSE2024001")
        String rollNumber,
        @Schema(description = "Student's full name.", example = "Aarav Sharma")
        String fullName,
        @Schema(description = "Student email address.", example = "aarav.sharma@example.com")
        String email,
        @Schema(description = "Academic department.", example = "CSE")
        String department,
        @Schema(description = "Current semester.", example = "4")
        Integer semester,
        @Schema(description = "Cumulative grade point average.", example = "8.7")
        Double cgpa,
        @Schema(description = "Whether the student record is active.", example = "true")
        Boolean active
) {
}
