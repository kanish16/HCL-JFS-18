package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestResponseDto;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodRequestJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodRequestRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Profile("postgres")
/**
 * Separation of Concerns: services contain application orchestration and delegate storage through repositories/adapters.
 */
public class BloodRequestService {

    private static final String OPEN = "OPEN";
    private static final String CANCELLED = "CANCELLED";
    private static final String FULFILLED = "FULFILLED";

    private final SpringDataBloodRequestRepository requestRepository;
    private final Clock clock;

    public BloodRequestService(SpringDataBloodRequestRepository requestRepository, Clock clock) {
        this.requestRepository = Objects.requireNonNull(requestRepository, "requestRepository is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @Transactional
    public BloodRequestResponseDto create(BloodRequestCreateDto request) {
        String requestId = generateRequestId();
        Instant now = Instant.now(clock);
        BloodRequestJpaEntity entity = new BloodRequestJpaEntity(
                requestId,
                request.hospitalName(),
                request.bloodGroup(),
                request.componentType(),
                request.unitsRequired(),
                request.urgency(),
                OPEN,
                now
        );
        return toResponse(requestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<BloodRequestResponseDto> findAll(Pageable pageable) {
        validateSort(pageable.getSort());
        return requestRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public BloodRequestResponseDto findById(String requestId) {
        return toResponse(findRequired(requestId));
    }

    @Transactional
    public BloodRequestResponseDto update(String requestId, BloodRequestCreateDto request) {
        BloodRequestJpaEntity entity = findRequired(requestId);
        requireOpen(entity);
        if (!entity.getIssuances().isEmpty()) {
            throw new IllegalStateException(
                    "Blood request '" + requestId + "' cannot be updated after units have been issued.");
        }
        entity.updateDetails(
                request.hospitalName(),
                request.bloodGroup(),
                request.componentType(),
                request.unitsRequired(),
                request.urgency()
        );
        return toResponse(requestRepository.save(entity));
    }

    @Transactional
    public BloodRequestResponseDto cancel(String requestId) {
        BloodRequestJpaEntity entity = findRequired(requestId);
        requireOpen(entity);
        entity.setStatus(CANCELLED);
        return toResponse(requestRepository.save(entity));
    }

    private BloodRequestResponseDto toResponse(BloodRequestJpaEntity entity) {
        return new BloodRequestResponseDto(
                entity.getRequestId(),
                entity.getHospitalName(),
                entity.getBloodGroup(),
                entity.getComponentType(),
                entity.getUnitsRequired(),
                entity.getUrgency(),
                entity.getStatus(),
                entity.getVersion(),
                entity.getCreatedAtUtc()
        );
    }

    private BloodRequestJpaEntity findRequired(String requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Blood Request ID '" + requestId + "' not found."));
    }

    private void requireOpen(BloodRequestJpaEntity entity) {
        if (!OPEN.equals(entity.getStatus())) {
            throw new IllegalStateException(
                    "Blood request '" + entity.getRequestId() + "' cannot be changed because its status is "
                            + entity.getStatus() + ".");
        }
    }

    private void validateSort(Sort sort) {
        for (Sort.Order order : sort) {
            if (!"urgency".equals(order.getProperty())
                    && !"createdAtUtc".equals(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Blood requests can only be sorted by urgency or createdAtUtc.");
            }
        }
    }

    private String generateRequestId() {
        String requestId;
        do {
            long suffix = ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L);
            requestId = "REQ-" + String.format(Locale.ROOT, "%015d", suffix);
        } while (requestRepository.existsById(requestId));
        return requestId;
    }
}
