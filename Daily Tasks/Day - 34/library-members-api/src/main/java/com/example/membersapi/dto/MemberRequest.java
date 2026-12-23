package com.example.membersapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to create or replace a library member")
public record MemberRequest(
        @Schema(description = "Member's full name", example = "Alex Morgan", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 100) @Pattern(regexp = ".*\\S.*")
        String fullName,

        @Schema(description = "Unique email address", example = "alex@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Email @Size(max = 255)
        String email,

        @Schema(description = "Contact phone number", example = "+1-555-0100")
        @Size(max = 20) @Pattern(regexp = ".*\\S.*")
        String phone,

        @Schema(description = "Membership plan", example = "PREMIUM", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 50) @Pattern(regexp = ".*\\S.*")
        String membershipType
) {
}
