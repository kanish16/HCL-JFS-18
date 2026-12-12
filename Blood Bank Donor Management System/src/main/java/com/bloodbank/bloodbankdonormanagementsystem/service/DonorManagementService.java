package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorEligibilityDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorRegistrationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.exception.DonorIneligibleException;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class DonorManagementService {

    private static final Logger log = LoggerFactory.getLogger(DonorManagementService.class);
    private static final int DONATION_COOLDOWN_DAYS = 90;

    private final CrudRepository<Donor, String> donorRepository;
    private final Clock clock;
    private final String persistenceMode;

    public DonorManagementService(
            CrudRepository<Donor, String> donorRepository,
            Clock clock,
            @Value("${app.persistence.mode:IN_MEMORY}") String persistenceMode) {
        this.donorRepository = Objects.requireNonNull(donorRepository, "donorRepository is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
        this.persistenceMode = persistenceMode;
    }

    public DonorEligibilityDto registerDonor(DonorRegistrationRequest request) {
        Objects.requireNonNull(request, "DonorRegistrationRequest is required");
        String correlationId = UUID.randomUUID().toString().substring(0, 8);

        Donor donor = new Donor(
                request.fullName(),
                request.age(),
                request.weightKg(),
                request.bloodGroup(),
                request.phone()
        );
        donor.validateEligibilityForDonation();
        donorRepository.save(donor);

        LocalDate todayUtc = LocalDate.now(clock);
        log.info("correlationId={} event=DONOR_REGISTERED donorId={} bloodGroup={} mode={}",
                correlationId, donor.getDonorId(), donor.getBloodGroup(), persistenceMode);

        return DonorEligibilityDto.fromDonor(donor, true, todayUtc, persistenceMode);
    }

    public DonorEligibilityDto evaluateDonorEligibility(String donorId) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalArgumentException("Donor ID '" + donorId + "' not found."));

        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);
        boolean eligibleNow = !todayUtc.isBefore(nextEligible);

        try {
            donor.validateEligibilityForDonation();
        } catch (DonorIneligibleException ex) {
            eligibleNow = false;
        }

        return DonorEligibilityDto.fromDonor(donor, eligibleNow, nextEligible, persistenceMode);
    }

    public List<DonorEligibilityDto> findEligibleDonorsByBloodGroup(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isBlank()) {
            throw new IllegalArgumentException("Blood group must not be blank.");
        }
        String normalizedGroup = bloodGroup.trim().toUpperCase();
        LocalDate todayUtc = LocalDate.now(clock);

        return donorRepository.findAll().stream()
                .filter(d -> d.getBloodGroup().equalsIgnoreCase(normalizedGroup))
                .map(d -> {
                    LocalDate nextEligible = calculateNextEligibleDate(d, todayUtc);
                    boolean eligibleNow = !todayUtc.isBefore(nextEligible);
                    return DonorEligibilityDto.fromDonor(d, eligibleNow, nextEligible, persistenceMode);
                })
                .filter(DonorEligibilityDto::eligibleNow)
                .toList();
    }

    private LocalDate calculateNextEligibleDate(Donor donor, LocalDate todayUtc) {
        return donor.getLastDonationDate()
                .map(lastDate -> {
                    LocalDate cooldownEnd = lastDate.plusDays(DONATION_COOLDOWN_DAYS);
                    return cooldownEnd.isAfter(todayUtc) ? cooldownEnd : todayUtc;
                })
                .orElse(todayUtc);
    }

    public String getActivePersistenceMode() {
        return persistenceMode;
    }
}