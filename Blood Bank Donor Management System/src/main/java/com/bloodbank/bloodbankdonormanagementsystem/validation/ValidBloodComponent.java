package com.bloodbank.bloodbankdonormanagementsystem.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = BloodComponentValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBloodComponent {

    String message() default "Invalid blood component type for this operation";

    boolean allowWholeBlood() default true;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}