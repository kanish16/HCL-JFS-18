package com.bloodbank.bloodbankdonormanagementsystem.config;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
/**
 * Spring Boot configuration: beans and infrastructure settings use constructor-based dependency wiring.
 */
public class IdSequenceInitializer {

    private final CrudRepository<Donor, String> donorRepository;
    private final CrudRepository<BloodUnit, String> bloodUnitRepository;

    public IdSequenceInitializer(
            CrudRepository<Donor, String> donorRepository,
            CrudRepository<BloodUnit, String> bloodUnitRepository) {
        this.donorRepository = donorRepository;
        this.bloodUnitRepository = bloodUnitRepository;
    }

    @PostConstruct
    public void syncCountersFromStorage() {
        donorRepository.findAll().stream()
                .map(Donor::getDonorId)
                .mapToInt(id -> parseNumericSuffix(id, "DNR-"))
                .max()
                .ifPresent(Donor::syncIdCounter);

        bloodUnitRepository.findAll().stream()
                .map(BloodUnit::getBarcode)
                .mapToInt(code -> parseNumericSuffix(code, "UNT-"))
                .max()
                .ifPresent(BloodUnit::syncUnitCounter);
    }

    private int parseNumericSuffix(String value, String prefix) {
        if (value == null || !value.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(value.substring(prefix.length()));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}