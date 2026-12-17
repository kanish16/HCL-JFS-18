package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.config.ApiErrorResponses;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorDonationDto;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodUnitRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/units")
@Profile("postgres")
@Tag(name = "2. Blood Units & FEFO Inventory (FR3)", description = "Database-paginated blood inventory sorted by First-Expiry-First-Out (FEFO)")
@ApiErrorResponses
/**
 * Separation of Concerns: controllers accept HTTP requests and delegate work to services.
 */
public class BloodUnitController {

    private final SpringDataBloodUnitRepository bloodUnitJpaRepository;

    public BloodUnitController(SpringDataBloodUnitRepository bloodUnitJpaRepository) {
        this.bloodUnitJpaRepository = bloodUnitJpaRepository;
    }

    @GetMapping
    @Operation(
            summary = "List blood units with DB-level pagination and FEFO sorting",
            description = "Defaults to sort=expiryDate,asc (FEFO). Filter optionally by bloodGroup and status (AVAILABLE, RESERVED, ISSUED, EXPIRED)."
    )
    public ResponseEntity<Page<DonorDonationDto>> listUnits(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "expiryDate", direction = Sort.Direction.ASC) Pageable pageable) {

        String normalizedGroup = (bloodGroup == null || bloodGroup.isBlank()) ? null : bloodGroup.trim();
        String normalizedStatus = (status == null || status.isBlank()) ? null : status.trim();

        Page<DonorDonationDto> page = bloodUnitJpaRepository
                .findInventory(normalizedGroup, normalizedStatus, pageable)
                .map(entity -> DonorDonationDto.fromBloodUnit(entity.toDomain()));

        return ResponseEntity.ok(page);
    }
}