package com.bloodbank.bloodbankdonormanagementsystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

// [CONCEPT: Custom Validation] Implements reusable component-value validation for DTO fields.
public class BloodComponentValidator implements ConstraintValidator<ValidBloodComponent, String> {

    private static final Set<String> ALL_COMPONENTS = Set.of("WHOLE_BLOOD", "PRBC", "PLATELETS", "FFP");
    private static final Set<String> TRANSFUSION_COMPONENTS = Set.of("PRBC", "PLATELETS", "FFP");

    private boolean allowWholeBlood;

    @Override
    public void initialize(ValidBloodComponent constraintAnnotation) {
        this.allowWholeBlood = constraintAnnotation.allowWholeBlood();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            // Defer null/blank reporting to @NotBlank so duplicate errors aren't emitted
            return true;
        }
        String normalized = value.trim().toUpperCase();
        Set<String> allowed = allowWholeBlood ? ALL_COMPONENTS : TRANSFUSION_COMPONENTS;

        if (!allowed.contains(normalized)) {
            context.disableDefaultConstraintViolation();
            String detail = allowWholeBlood
                    ? "Component must be one of WHOLE_BLOOD, PRBC, PLATELETS, or FFP"
                    : "Hospital transfusion requests only accept separated components (PRBC, PLATELETS, or FFP); WHOLE_BLOOD is not permitted";
            context.buildConstraintViolationWithTemplate(detail).addConstraintViolation();
            return false;
        }
        return true;
    }
}