package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorDonationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.HospitalBloodRequestCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceCreateDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Application component: small, focused class or interface owned by this package.
 */

class CustomValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void customValidatorAllowsWholeBloodForDonorDonationsButBlocksForHospitalRequests() {
        DonorDonationRequest validDonation = new DonorDonationRequest("WHOLE_BLOOD");
        assertTrue(validator.validate(validDonation).isEmpty());

        HospitalBloodRequestCreateDto invalidHospitalOrder = new HospitalBloodRequestCreateDto(
                "Apollo Hospital", "O-", "WHOLE_BLOOD", 2, "STAT");
        Set<ConstraintViolation<HospitalBloodRequestCreateDto>> violations = validator.validate(invalidHospitalOrder);

        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("WHOLE_BLOOD is not permitted"));
    }

    @Test
    void customValidatorRejectsUnknownComponentType() {
        DonorDonationRequest unknownComponent = new DonorDonationRequest("STEM_CELLS");
        Set<ConstraintViolation<DonorDonationRequest>> violations = validator.validate(unknownComponent);

        assertEquals(1, violations.size());
        assertTrue(violations.iterator().next().getMessage().contains("WHOLE_BLOOD, PRBC, PLATELETS, or FFP"));
    }

    @Test
    void unitIssuanceDtoValidatesIdPatternsAndNonNegativeFee() {
        UnitIssuanceCreateDto invalidIssuance = new UnitIssuanceCreateDto(
                "BAD-1", "UNT-5001", new BigDecimal("-50.00"));
        Set<ConstraintViolation<UnitIssuanceCreateDto>> violations = validator.validate(invalidIssuance);

        assertEquals(2, violations.size());
    }
}