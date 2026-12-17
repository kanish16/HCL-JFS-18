package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.config.ApiErrorResponses;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorDonationDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/v1/units")
@Tag(name = "2. Blood Units & FEFO Inventory (FR3)", description = "Paginated blood inventory sorted by First-Expiry-First-Out (FEFO)")
@ApiErrorResponses
public class BloodUnitController {

    private final CrudRepository<BloodUnit, String> bloodUnitRepository;

    public BloodUnitController(CrudRepository<BloodUnit, String> bloodUnitRepository) {
        this.bloodUnitRepository = bloodUnitRepository;
    }

    @GetMapping
    @Operation(
            summary = "List blood units with pagination and FEFO sorting",
            description = "Defaults to sort=expiryDate,asc (FEFO). Filter by bloodGroup and status (AVAILABLE, RESERVED, ISSUED, EXPIRED)."
    )
    // [CONCEPT: Pagination & Sorting] Returns a Spring Page of inventory with FEFO sorting defaults.
    public ResponseEntity<Page<DonorDonationDto>> listUnits(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "expiryDate", direction = Sort.Direction.ASC) Pageable pageable) {

        List<DonorDonationDto> matched = bloodUnitRepository.findAll().stream()
                .map(DonorDonationDto::fromBloodUnit)
                .filter(u -> bloodGroup == null || bloodGroup.isBlank() || u.bloodGroup().equalsIgnoreCase(bloodGroup.trim()))
                .filter(u -> status == null || status.isBlank() || u.status().equalsIgnoreCase(status.trim()))
                .sorted(buildUnitComparator(pageable.getSort()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), matched.size());
        List<DonorDonationDto> pageContent = start >= matched.size() ? List.of() : matched.subList(start, end);
        return ResponseEntity.ok(new PageImpl<>(pageContent, pageable, matched.size()));
    }

    private Comparator<DonorDonationDto> buildUnitComparator(Sort sort) {
        Comparator<DonorDonationDto> comparator = Comparator.comparing(DonorDonationDto::expiryDate);
        for (Sort.Order order : sort) {
            Comparator<DonorDonationDto> next = switch (order.getProperty()) {
                case "collectionDate" -> Comparator.comparing(DonorDonationDto::collectionDate);
                case "bloodGroup" -> Comparator.comparing(DonorDonationDto::bloodGroup);
                case "unitBarcode" -> Comparator.comparing(DonorDonationDto::unitBarcode);
                default -> Comparator.comparing(DonorDonationDto::expiryDate);
            };
            if (order.isDescending()) {
                next = next.reversed();
            }
            comparator = next;
        }
        return comparator;
    }
}