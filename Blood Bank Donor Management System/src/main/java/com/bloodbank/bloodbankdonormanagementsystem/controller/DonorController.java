package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.config.ApiErrorResponses;
import com.bloodbank.bloodbankdonormanagementsystem.dto.*;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/donors")
@Tag(name = "1. Donors & Eligibility (FR1)", description = "Donor onboarding, 90-day cooldown evaluation, profile updates, and donor-scoped blood collection history")
@ApiErrorResponses
/**
 * Separation of Concerns: controllers accept HTTP requests and delegate work to services.
 */
public class DonorController {

    private final DonorManagementService donorManagementService;

    // [CONCEPT: Constructor DI] The service is injected by constructor for immutability and testability.
    public DonorController(DonorManagementService donorManagementService) {
        this.donorManagementService = Objects.requireNonNull(donorManagementService, "donorManagementService is required");
    }

    @PostMapping
    @Operation(
            summary = "Register a new blood donor",
            description = "Validates age (18–65), weight (>= 50.0 kg), ABO/Rh blood group, and 10-digit phone, persists the donor, and returns masked PII with immediate eligibility."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Donor successfully registered",
            headers = @Header(name = "Location", description = "URI of the newly created donor resource", schema = @Schema(type = "string", example = "/api/v1/donors/DNR-1003")),
            content = @Content(schema = @Schema(implementation = DonorEligibilityDto.class))
    )
    // [CONCEPT: DTO & Validation] A request DTO is validated and a response DTO is returned instead of an entity.
    public ResponseEntity<DonorEligibilityDto> registerDonor(@Valid @RequestBody DonorRegistrationRequest request) {
        DonorEligibilityDto created = donorManagementService.registerDonor(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{donorId}")
                .buildAndExpand(created.donorId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List registered donors with optional blood group and eligibility filters",
            description = "Returns all donors matching optional ABO/Rh bloodGroup and eligibleOnly flags with masked phone numbers."
    )
    @ApiResponse(responseCode = "200", description = "Filtered donor list retrieved")
    public ResponseEntity<List<DonorEligibilityDto>> listDonors(
            @Parameter(description = "Optional ABO/Rh blood group filter", example = "O-")
            @RequestParam(required = false) String bloodGroup,
            @Parameter(description = "When true, returns only donors eligible to donate today", example = "true")
            @RequestParam(defaultValue = "false") boolean eligibleOnly) {
        return ResponseEntity.ok(donorManagementService.findAllDonors(bloodGroup, eligibleOnly));
    }

    @GetMapping("/{donorId}")
    @Operation(summary = "Get donor profile and eligibility summary by ID")
    @ApiResponse(responseCode = "200", description = "Donor profile found")
    public ResponseEntity<DonorEligibilityDto> getDonorById(
            @Parameter(description = "Donor identifier", example = "DNR-1003")
            @PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.findDonorById(donorId));
    }

    @GetMapping("/{donorId}/eligibility")
    @Operation(
            summary = "Evaluate detailed 90-day donation cooldown eligibility",
            description = "Computes lastDonationDate, nextEligibleDate (UTC), and remainingCooldownDays for a donor."
    )
    @ApiResponse(responseCode = "200", description = "Detailed cooldown calculation returned")
    public ResponseEntity<DonorEligibilityDetailDto> getDonorEligibility(
            @Parameter(description = "Donor identifier", example = "DNR-1003")
            @PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.getDetailedEligibility(donorId));
    }

    @PatchMapping("/{donorId}")
    @Operation(
            summary = "Partially update donor weight or phone number",
            description = "Updates mutable contact/weight fields while preserving donorId and donation cooldown history."
    )
    @ApiResponse(responseCode = "200", description = "Donor profile updated")
    public ResponseEntity<DonorEligibilityDto> updateDonor(
            @Parameter(description = "Donor identifier", example = "DNR-1003")
            @PathVariable String donorId,
            @Valid @RequestBody DonorUpdateRequest request) {
        return ResponseEntity.ok(donorManagementService.updateDonor(donorId, request));
    }

    @GetMapping("/{donorId}/donations")
    @Operation(
            summary = "List blood units donated by a specific donor (Nested Resource)",
            description = "Returns all bagged blood units collected from the donor, sorted newest collectionDate first."
    )
    @ApiResponse(responseCode = "200", description = "Donor donation history retrieved")
    public ResponseEntity<List<DonorDonationDto>> listDonorDonations(
            @Parameter(description = "Donor identifier", example = "DNR-1003")
            @PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.getDonationsForDonor(donorId));
    }

    @PostMapping("/{donorId}/donations")
    @Operation(
            summary = "Record a new blood donation for an eligible donor (Nested Resource)",
            description = "Verifies the donor is past their 90-day cooldown, creates a new AVAILABLE BloodUnit with component-specific shelf life, and resets the donor's cooldown clock."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Donation recorded and blood unit bagged",
            headers = @Header(name = "Location", description = "URI of the bagged unit under the donor", schema = @Schema(type = "string", example = "/api/v1/donors/DNR-1003/donations/UNT-5036")),
            content = @Content(schema = @Schema(implementation = DonorDonationDto.class))
    )
    public ResponseEntity<DonorDonationDto> recordDonorDonation(
            @Parameter(description = "Donor identifier", example = "DNR-1003")
            @PathVariable String donorId,
            @Valid @RequestBody DonorDonationRequest request) {
        DonorDonationDto created = donorManagementService.recordDonationForDonor(donorId, request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{unitBarcode}")
                .buildAndExpand(created.unitBarcode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/page")
    @io.swagger.v3.oas.annotations.Operation(
            summary = "List registered donors with pagination and multi-field sorting",
            description = "Supports ?page=0&size=10&sort=fullName,asc (sortable by donorId, fullName, bloodGroup, nextEligibleDate)."
    )
    // [CONCEPT: Pagination & Sorting] Pageable carries page, size, and sort parameters into the service.
    public ResponseEntity<org.springframework.data.domain.Page<DonorEligibilityDto>> listDonorsPaged(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(defaultValue = "false") boolean eligibleOnly,
            @org.springframework.data.web.PageableDefault(size = 10, sort = "donorId")
            org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(donorManagementService.findDonorsPage(bloodGroup, eligibleOnly, pageable));
    }

}