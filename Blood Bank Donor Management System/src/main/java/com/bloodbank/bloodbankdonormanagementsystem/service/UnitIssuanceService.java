package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.exception.IncompatibleBloodUnitException;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.RequestStatus;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.ConcurrentModificationException;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

public class UnitIssuanceService {

    private static final Logger log = LoggerFactory.getLogger(UnitIssuanceService.class);
    private static final AtomicInteger ISSUANCE_SEQ = new AtomicInteger(8000);

    private final CrudRepository<BloodRequest, String> requestRepo;
    private final CrudRepository<BloodUnit, String> unitRepo;
    private final Map<String, UnitIssuanceResultDto> issuanceLedger = new ConcurrentHashMap<>();
    private final Clock clock;

    public UnitIssuanceService(CrudRepository<BloodRequest, String> requestRepo,
                               CrudRepository<BloodUnit, String> unitRepo) {
        this(requestRepo, unitRepo, Clock.systemUTC());
    }

    public UnitIssuanceService(CrudRepository<BloodRequest, String> requestRepo,
                               CrudRepository<BloodUnit, String> unitRepo,
                               Clock clock) {
        this.requestRepo = requestRepo;
        this.unitRepo = unitRepo;
        this.clock = clock;
    }

    @Transactional(rollbackFor = Exception.class)
    public UnitIssuanceResultDto issueUnitAtomically(
            String requestId,
            String unitBarcode,
            BigDecimal processingFee,
            BooleanSupplier postMutationHook) {
        String correlationId = UUID.randomUUID().toString().substring(0, 8);
        BloodRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request ID '" + requestId + "' not found."));
        BloodUnit unit = unitRepo.findById(unitBarcode)
                .orElseThrow(() -> new IllegalArgumentException("Barcode '" + unitBarcode + "' not found."));

        long expectedUnitVersion = unit.getVersion();
        long expectedRequestVersion = request.getVersion();
        validateIssuancePreconditions(request, unit, processingFee);

        // Deterministic dual-lock ordering (unit -> request) prevents deadlock
        synchronized (unit) {
            synchronized (request) {
                verifyVersionsAndAvailability(
                        correlationId, request, unit, expectedRequestVersion, expectedUnitVersion);

                UnitStatus prevUnitStatus = unit.getStatus();
                RequestStatus prevReqStatus = request.getStatus();
                int prevFulfilled = request.getUnitsFulfilled();

                try {
                    return executeAtomicIssuance(
                            correlationId, request, unit, processingFee, postMutationHook);
                } catch (RuntimeException ex) {
                    rollbackInMemoryState(unit, prevUnitStatus, expectedUnitVersion,
                            request, prevReqStatus, prevFulfilled, expectedRequestVersion);
                    log.error("correlationId={} event=TRANSACTION_ROLLED_BACK requestId={} unitBarcode={} reason={}",
                            correlationId, requestId, unitBarcode, ex.getMessage());
                    throw ex;
                }
            }
        }
    }

    private void verifyVersionsAndAvailability(
            String correlationId,
            BloodRequest request,
            BloodUnit unit,
            long expectedRequestVersion,
            long expectedUnitVersion) {
        if (unit.getVersion() != expectedUnitVersion || !unit.getStatus().isAvailableForIssue()) {
            log.warn("correlationId={} event=UNIT_OPTIMISTIC_LOCK_CONFLICT unitBarcode={} expectedVersion={} actualVersion={}",
                    correlationId, unit.getBarcode(), expectedUnitVersion, unit.getVersion());
            throw new ConcurrentModificationException(
                    "Optimistic lock conflict: BloodUnit " + unit.getBarcode() + " was modified by another transaction.");
        }
        if (request.getVersion() != expectedRequestVersion || !request.getStatus().isOpen()) {
            log.warn("correlationId={} event=REQUEST_OPTIMISTIC_LOCK_CONFLICT requestId={} expectedVersion={} actualVersion={}",
                    correlationId, request.getRequestId(), expectedRequestVersion, request.getVersion());
            throw new ConcurrentModificationException(
                    "Optimistic lock conflict: BloodRequest " + request.getRequestId() + " was modified by another transaction.");
        }
    }

    private UnitIssuanceResultDto executeAtomicIssuance(
            String correlationId,
            BloodRequest request,
            BloodUnit unit,
            BigDecimal processingFee,
            BooleanSupplier postMutationHook) {
        Instant nowUtc = Instant.now(clock);
        BigDecimal normalizedFee = processingFee.setScale(2, RoundingMode.HALF_UP);
        String issuanceId = "ISS-" + ISSUANCE_SEQ.incrementAndGet();

        unit.setStatus(new UnitStatus.Issued(request.getRequestId(), request.getHospitalName(), nowUtc));
        unit.incrementVersion();
        unitRepo.save(unit);

        int newFulfilled = request.getUnitsFulfilled() + 1;
        request.setUnitsFulfilled(newFulfilled);
        if (newFulfilled >= request.getUnitsRequired()) {
            request.setStatus(new RequestStatus.Fulfilled(unit.getBarcode(), nowUtc));
        }
        request.incrementVersion();
        requestRepo.save(request);

        if (postMutationHook != null && !postMutationHook.getAsBoolean()) {
            throw new IllegalStateException("Downstream billing/audit persistence failed.");
        }

        UnitIssuanceResultDto result = new UnitIssuanceResultDto(
                issuanceId, correlationId, request.getRequestId(), unit.getBarcode(),
                request.getHospitalName(), normalizedFee, nowUtc,
                unit.getVersion(), request.getVersion()
        );
        issuanceLedger.put(unit.getBarcode(), result);

        log.info("correlationId={} event=UNIT_ISSUED issuanceId={} requestId={} unitBarcode={} feeUtc={}",
                correlationId, issuanceId, request.getRequestId(), unit.getBarcode(), normalizedFee);
        return result;
    }

    private void validateIssuancePreconditions(BloodRequest request, BloodUnit unit, BigDecimal processingFee) {
        Objects.requireNonNull(processingFee, "Processing fee is required");
        if (processingFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Processing fee cannot be negative (NFR-06)");
        }
        if (!request.getStatus().isOpen()) {
            throw new IllegalArgumentException("Request is already closed: " + request.getStatus().displayLabel());
        }
        if (!unit.getStatus().isAvailableForIssue()) {
            throw new IllegalArgumentException("Unit is unavailable: " + unit.getStatus().displayLabel());
        }
        if (issuanceLedger.containsKey(unit.getBarcode())) {
            throw new IllegalStateException("Duplicate issuance blocked for barcode: " + unit.getBarcode());
        }
        if (!request.getComponentType().equalsIgnoreCase(unit.getComponentType())) {
            throw new IncompatibleBloodUnitException(
                    "Component mismatch: unit is " + unit.getComponentType()
                            + " but request requires " + request.getComponentType());
        }
        CompatibilityStrategy strategy = CompatibilityStrategy.getStrategyForComponent(request.getComponentType());
        if (!strategy.getCompatibleDonorGroups(request.getBloodGroup()).contains(unit.getBloodGroup())) {
            throw new IncompatibleBloodUnitException(unit.getBloodGroup(), request.getBloodGroup());
        }
    }

    private void rollbackInMemoryState(
            BloodUnit unit, UnitStatus prevUnitStatus, long prevUnitVersion,
            BloodRequest request, RequestStatus prevReqStatus, int prevFulfilled, long prevReqVersion) {
        unit.setStatus(prevUnitStatus);
        unit.setVersion(prevUnitVersion);
        unitRepo.save(unit);

        request.setStatus(prevReqStatus);
        request.setUnitsFulfilled(prevFulfilled);
        request.setVersion(prevReqVersion);
        requestRepo.save(request);
    }

    public int getIssuedLedgerCount() {
        return issuanceLedger.size();
    }
}