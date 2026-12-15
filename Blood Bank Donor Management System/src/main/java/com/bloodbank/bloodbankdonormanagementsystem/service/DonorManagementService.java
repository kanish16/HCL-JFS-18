package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorEligibilityDetailDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorEligibilityDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorRegistrationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorUpdateRequest;
import com.bloodbank.bloodbankdonormanagementsystem.exception.DonorIneligibleException;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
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
                .orElseThrow(() -> new NoSuchElementException("Donor ID '" + donorId + "' not found."));

        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(donor, todayUtc, nextEligible);

        return DonorEligibilityDto.fromDonor(donor, eligibleNow, nextEligible, persistenceMode);
    }

    public List<DonorEligibilityDto> findEligibleDonorsByBloodGroup(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isBlank()) {
            throw new IllegalArgumentException("Blood group must not be blank.");
        }
        return findAllDonors(bloodGroup, true);
    }

    public List<DonorEligibilityDto> findAllDonors(String bloodGroup, boolean eligibleOnly) {
        LocalDate todayUtc = LocalDate.now(clock);
        String normalizedGroup = (bloodGroup == null || bloodGroup.isBlank())
                ? null
                : bloodGroup.trim().toUpperCase();

        return donorRepository.findAll().stream()
                .filter(d -> normalizedGroup == null || d.getBloodGroup().equalsIgnoreCase(normalizedGroup))
                .map(d -> {
                    LocalDate nextEligible = calculateNextEligibleDate(d, todayUtc);
                    boolean eligibleNow = isCurrentlyEligible(d, todayUtc, nextEligible);
                    return DonorEligibilityDto.fromDonor(d, eligibleNow, nextEligible, persistenceMode);
                })
                .filter(dto -> !eligibleOnly || dto.eligibleNow())
                .toList();
    }

    public DonorEligibilityDto findDonorById(String donorId) {
        return evaluateDonorEligibility(donorId);
    }

    public DonorEligibilityDetailDto getDetailedEligibility(String donorId) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new NoSuchElementException("Donor ID '" + donorId + "' not found."));

        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(donor, todayUtc, nextEligible);
        long remainingDays = eligibleNow ? 0L : ChronoUnit.DAYS.between(todayUtc, nextEligible);

        return new DonorEligibilityDetailDto(
                donor.getDonorId(),
                donor.getBloodGroup(),
                eligibleNow,
                donor.getLastDonationDate().orElse(null),
                nextEligible,
                remainingDays
        );
    }

    public DonorEligibilityDto updateDonor(String donorId, DonorUpdateRequest update) {
        Donor existing = donorRepository.findById(donorId)
                .orElseThrow(() -> new NoSuchElementException("Donor ID '" + donorId + "' not found."));

        double updatedWeight = update.weightKg() != null ? update.weightKg() : existing.getWeightKg();
        String updatedPhone = update.phone() != null ? update.phone() : existing.getPhone();

        existing.updateContactAndWeight(updatedWeight, updatedPhone);
        donorRepository.save(existing);

        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(existing, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(existing, todayUtc, nextEligible);

        log.info("event=DONOR_UPDATED donorId={} mode={}", donorId, persistenceMode);
        return DonorEligibilityDto.fromDonor(existing, eligibleNow, nextEligible, persistenceMode);
    }

    private LocalDate calculateNextEligibleDate(Donor donor, LocalDate todayUtc) {
        return donor.getLastDonationDate()
                .map(lastDate -> {
                    LocalDate cooldownEnd = lastDate.plusDays(DONATION_COOLDOWN_DAYS);
                    return cooldownEnd.isAfter(todayUtc) ? cooldownEnd : todayUtc;
                })
                .orElse(todayUtc);
    }

    private boolean isCurrentlyEligible(Donor donor, LocalDate todayUtc, LocalDate nextEligible) {
        if (todayUtc.isBefore(nextEligible)) {
            return false;
        }
        try {
            donor.validateEligibilityForDonation();
            return true;
        } catch (DonorIneligibleException ex) {
            return false;
        }
    }

    public String getActivePersistenceMode() {
        return persistenceMode;
    }
}