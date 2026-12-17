package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.validation.ValidBloodComponent;
import jakarta.validation.constraints.*;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record HospitalBloodRequestCreateDto(
        @NotBlank(message = "Hospital name is required")
        @Size(min = 3, max = 120, message = "Hospital name must be between 3 and 120 characters")
        String hospitalName,

        @NotBlank(message = "Blood group is required")
        @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "Blood group must be one of A+, A-, B+, B-, AB+, AB-, O+, O-")
        String bloodGroup,

        @NotBlank(message = "Component type is required")
        @ValidBloodComponent(allowWholeBlood = false)
        String componentType,

        @NotNull(message = "Units required is mandatory")
        @Min(value = 1, message = "At least 1 blood unit must be requested")
        @Max(value = 20, message = "Single request cannot exceed 20 units")
        Integer unitsRequired,

        @NotBlank(message = "Urgency level is required")
        @Pattern(regexp = "^(STAT|URGENT|ROUTINE)$", message = "Urgency must be STAT, URGENT, or ROUTINE")
        String urgency
) {
    public HospitalBloodRequestCreateDto {
        if (hospitalName != null) hospitalName = hospitalName.trim();
        if (bloodGroup != null) bloodGroup = bloodGroup.trim().toUpperCase();
        if (componentType != null) componentType = componentType.trim().toUpperCase();
        if (urgency != null) urgency = urgency.trim().toUpperCase();
    }
}