package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceResponseDto;
import com.bloodbank.bloodbankdonormanagementsystem.exception.IncompatibleBloodUnitException;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodRequestJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodUnitJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.UnitIssuanceJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodRequestRepository;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodUnitRepository;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataUnitIssuanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@Profile("postgres")
/**
 * Transactional domain service: one atomic operation protects unit status, issuance, and request fulfilment. Request A -> 201 Created; Request B -> 409 Conflict.
 */
public class AtomicUnitIssuanceService {

    private static final Logger log = LoggerFactory.getLogger(AtomicUnitIssuanceService.class);

    private final SpringDataBloodRequestRepository requestRepository;
    private final SpringDataBloodUnitRepository unitRepository;
    private final SpringDataUnitIssuanceRepository issuanceRepository;
    private final Clock clock;

    public AtomicUnitIssuanceService(
            SpringDataBloodRequestRepository requestRepository,
            SpringDataBloodUnitRepository unitRepository,
            SpringDataUnitIssuanceRepository issuanceRepository,
            Clock clock) {
        this.requestRepository = requestRepository;
        this.unitRepository = unitRepository;
        this.issuanceRepository = issuanceRepository;
        this.clock = clock;
    }

    // [CONCEPT: Transaction & Optimistic Locking]
    // Race example: Request A -> 201 Created; Request B -> 409 Conflict.
    @Transactional
    public UnitIssuanceResponseDto issueUnitAtomically(UnitIssuanceCreateDto dto) {
        BloodRequestJpaEntity request = requestRepository.findById(dto.requestId())
                .orElseThrow(() -> new NoSuchElementException("Blood Request ID '" + dto.requestId() + "' not found."));
        if (!"OPEN".equalsIgnoreCase(request.getStatus())) {
            throw new IllegalStateException(
                    "Blood request '" + request.getRequestId() + "' cannot be fulfilled because its status is "
                            + request.getStatus() + ".");
        }

        BloodUnitJpaEntity unit = unitRepository.findById(dto.unitBarcode())
                .orElseThrow(() -> new NoSuchElementException("Blood Unit barcode '" + dto.unitBarcode() + "' not found."));

        if (!"AVAILABLE".equalsIgnoreCase(unit.getStatus())) {
            throw new IllegalStateException(
                    "Blood unit '" + unit.getBarcode() + "' cannot be issued because current status is " + unit.getStatus() + ".");
        }

        LocalDate todayUtc = LocalDate.now(clock);
        if (unit.getExpiryDate().isBefore(todayUtc)) {
            throw new IncompatibleBloodUnitException(
                    "Blood unit '" + unit.getBarcode() + "' expired on " + unit.getExpiryDate() + " and cannot be issued.");
        }

        if (!request.getComponentType().equalsIgnoreCase(unit.getComponentType())) {
            throw new IncompatibleBloodUnitException(
                    "Component mismatch: request requires " + request.getComponentType()
                            + " but unit '" + unit.getBarcode() + "' is " + unit.getComponentType() + ".");
        }

        if (!isAboRhCompatible(unit.getBloodGroup(), request.getBloodGroup())) {
            throw new IncompatibleBloodUnitException(
                    "ABO/Rh incompatible: donor unit " + unit.getBloodGroup()
                            + " cannot be transfused to patient group " + request.getBloodGroup() + ".");
        }

        Instant nowUtc = Instant.now(clock);
        String issuanceId = "ISS-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        // Mutating BloodUnitJpaEntity triggers Hibernate @Version optimistic lock check on commit
        unit.setStatusFromDomain(new UnitStatus.Issued(request.getRequestId(), issuanceId, nowUtc));
        BloodUnitJpaEntity savedUnit = unitRepository.saveAndFlush(unit);

        UnitIssuanceJpaEntity issuance = new UnitIssuanceJpaEntity(
                issuanceId,
                request,
                savedUnit,
                dto.processingFee(),
                nowUtc
        );
        issuanceRepository.saveAndFlush(issuance);

        if (request.getIssuances().size() + 1 >= request.getUnitsRequired()) {
            request.setStatus("FULFILLED");
            requestRepository.save(request);
        }

        log.info("event=UNIT_ISSUED_ATOMICALLY issuanceId={} requestId={} unitBarcode={} newVersion={}",
                issuanceId, request.getRequestId(), savedUnit.getBarcode(), savedUnit.getVersion());

        return new UnitIssuanceResponseDto(
                issuanceId,
                request.getRequestId(),
                savedUnit.getBarcode(),
                savedUnit.getBloodGroup(),
                savedUnit.getComponentType(),
                dto.processingFee(),
                savedUnit.getVersion(),
                nowUtc
        );
    }

    private boolean isAboRhCompatible(String donorGroup, String recipientGroup) {
        if (donorGroup.endsWith("+") && recipientGroup.endsWith("-")) {
            return false;
        }
        String dAbo = donorGroup.substring(0, donorGroup.length() - 1);
        String rAbo = recipientGroup.substring(0, recipientGroup.length() - 1);
        return switch (rAbo) {
            case "AB" -> true;
            case "A" -> dAbo.equals("A") || dAbo.equals("O");
            case "B" -> dAbo.equals("B") || dAbo.equals("O");
            case "O" -> dAbo.equals("O");
            default -> false;
        };
    }
}