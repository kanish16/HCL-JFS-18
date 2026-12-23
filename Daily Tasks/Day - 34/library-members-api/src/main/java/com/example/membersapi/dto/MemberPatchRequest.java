package com.example.membersapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Optional member fields to update; omitted or null fields remain unchanged")
public record MemberPatchRequest(
        @Schema(description = "Replacement full name", example = "Alex Morgan")
        @Size(max = 100) @Pattern(regexp = ".*\\S.*")
        String fullName,

        @Schema(description = "Replacement unique email", example = "alex@example.com")
        @Email @Size(max = 255) @Pattern(regexp = ".*\\S.*")
        String email,

        @Schema(description = "Replacement contact phone number", example = "+1-555-0100")
        @Size(max = 20) @Pattern(regexp = ".*\\S.*")
        String phone,

        @Schema(description = "Replacement membership plan", example = "STANDARD")
        @Size(max = 50) @Pattern(regexp = ".*\\S.*")
        String membershipType,

        @Schema(description = "Whether the membership is active", example = "true")
        Boolean active
) {
}
