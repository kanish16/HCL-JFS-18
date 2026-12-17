package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.config.ApiErrorResponses;
import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceResponseDto;
import com.bloodbank.bloodbankdonormanagementsystem.service.AtomicUnitIssuanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/issuances")
@Profile("postgres")
@Tag(name = "3. Atomic Unit Issuance (FR6)", description = "Concurrency-safe blood unit issuance guarded by @Transactional, @Version optimistic locking, and DB UNIQUE constraint")
@ApiErrorResponses
/**
 * REST API quality: constructor DI receives the issuance service and returns 201 Created with a Location header.
 */
public class IssuanceController {

    private final AtomicUnitIssuanceService issuanceService;

    // [CONCEPT: Constructor DI] Injected service dependency keeps the controller focused and testable.
    public IssuanceController(AtomicUnitIssuanceService issuanceService) {
        this.issuanceService = issuanceService;
    }

    @PostMapping
    @Operation(
            summary = "Atomically issue an available blood unit to a hospital request",
            description = "Validates ABO/Rh compatibility, component match, and expiry inside a single @Transactional boundary guarded by @Version optimistic locking and a UNIQUE unit_barcode constraint (returns 409 Conflict on concurrent double-issue)."
    )
    @ApiResponse(responseCode = "201", description = "Unit issued and inventory version incremented")
    // [CONCEPT: HTTP 201 & Location] Returns a newly created resource plus its Location header.
    public ResponseEntity<UnitIssuanceResponseDto> issueUnit(@Valid @RequestBody UnitIssuanceCreateDto request) {
        UnitIssuanceResponseDto created = issuanceService.issueUnitAtomically(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{issuanceId}")
                .buildAndExpand(created.issuanceId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}