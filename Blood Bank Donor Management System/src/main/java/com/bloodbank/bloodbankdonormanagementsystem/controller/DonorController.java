package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.dto.*;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/donors")
public class DonorController {

    private final DonorManagementService donorManagementService;

    public DonorController(DonorManagementService donorManagementService) {
        this.donorManagementService = Objects.requireNonNull(donorManagementService, "donorManagementService is required");
    }

    @PostMapping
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
    public ResponseEntity<List<DonorEligibilityDto>> listDonors(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(defaultValue = "false") boolean eligibleOnly) {
        return ResponseEntity.ok(donorManagementService.findAllDonors(bloodGroup, eligibleOnly));
    }

    @GetMapping("/{donorId}")
    public ResponseEntity<DonorEligibilityDto> getDonorById(@PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.findDonorById(donorId));
    }

    @GetMapping("/{donorId}/eligibility")
    public ResponseEntity<DonorEligibilityDetailDto> getDonorEligibility(@PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.getDetailedEligibility(donorId));
    }

    @PatchMapping("/{donorId}")
    public ResponseEntity<DonorEligibilityDto> updateDonor(
            @PathVariable String donorId,
            @Valid @RequestBody DonorUpdateRequest request) {
        return ResponseEntity.ok(donorManagementService.updateDonor(donorId, request));
    }

    @GetMapping("/{donorId}/donations")
    public ResponseEntity<List<DonorDonationDto>> listDonorDonations(@PathVariable String donorId) {
        return ResponseEntity.ok(donorManagementService.getDonationsForDonor(donorId));
    }

    @PostMapping("/{donorId}/donations")
    public ResponseEntity<DonorDonationDto> recordDonorDonation(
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
}