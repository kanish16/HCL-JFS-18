package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.config.ApiErrorResponses;
import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestResponseDto;
import com.bloodbank.bloodbankdonormanagementsystem.service.BloodRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/requests")
@Profile("postgres")
@Tag(name = "4. Blood Requests", description = "Create, browse, update, and cancel hospital blood requests")
@ApiErrorResponses
/**
 * Separation of Concerns: controllers accept HTTP requests and delegate work to services.
 */
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;

    public BloodRequestController(BloodRequestService bloodRequestService) {
        this.bloodRequestService = bloodRequestService;
    }

    @PostMapping
    @Operation(summary = "Create a hospital blood request")
    @ApiResponse(
            responseCode = "201",
            description = "Blood request created",
            headers = @Header(
                    name = "Location",
                    description = "URI of the newly created blood request",
                    schema = @Schema(type = "string", example = "/api/v1/requests/REQ-3003")
            )
    )
    public ResponseEntity<BloodRequestResponseDto> create(
            @Valid @RequestBody BloodRequestCreateDto request) {
        BloodRequestResponseDto created = bloodRequestService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{requestId}")
                .buildAndExpand(created.requestId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List blood requests with pagination and sorting",
            description = "Sort by urgency or createdAtUtc. Defaults to urgency ascending, then creation time ascending."
    )
    public ResponseEntity<Page<BloodRequestResponseDto>> findAll(
            @Parameter(description = "Page index, page size, and sorting by urgency or createdAtUtc")
            @PageableDefault(size = 10, sort = {"urgency", "createdAtUtc"}, direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(bloodRequestService.findAll(pageable));
    }

    @GetMapping("/{requestId}")
    @Operation(summary = "Get a blood request by ID")
    public ResponseEntity<BloodRequestResponseDto> findById(@PathVariable String requestId) {
        return ResponseEntity.ok(bloodRequestService.findById(requestId));
    }

    @PutMapping("/{requestId}")
    @Operation(summary = "Replace the details of an open blood request")
    public ResponseEntity<BloodRequestResponseDto> update(
            @PathVariable String requestId,
            @Valid @RequestBody BloodRequestCreateDto request) {
        return ResponseEntity.ok(bloodRequestService.update(requestId, request));
    }

    @PatchMapping("/{requestId}/cancel")
    @Operation(summary = "Cancel an open blood request")
    public ResponseEntity<BloodRequestResponseDto> cancel(@PathVariable String requestId) {
        return ResponseEntity.ok(bloodRequestService.cancel(requestId));
    }

    @DeleteMapping("/{requestId}")
    @Operation(
            summary = "Cancel a blood request",
            description = "Performs a logical cancellation; request rows are retained for issuance history."
    )
    public ResponseEntity<BloodRequestResponseDto> delete(@PathVariable String requestId) {
        return ResponseEntity.ok(bloodRequestService.cancel(requestId));
    }
}
