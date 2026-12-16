package com.bloodbank.bloodbankdonormanagementsystem.config;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ProblemDetail;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
        @ApiResponse(
                responseCode = "400",
                description = "Validation Failed or Malformed Request Payload",
                content = @Content(
                        mediaType = "application/problem+json",
                        schema = @Schema(implementation = ProblemDetail.class),
                        examples = @ExampleObject(
                                name = "ValidationFailed",
                                value = """
                                        {
                                          "type": "https://bloodbank.example.com/errors/validation-failed",
                                          "title": "Validation Failed",
                                          "status": 400,
                                          "detail": "weightKg: Donor weight must be at least 50.0 kg",
                                          "instance": "/api/v1/donors",
                                          "correlationId": "a1b2c3d4",
                                          "timestampUtc": "2026-12-16T06:15:00Z"
                                        }
                                        """
                        )
                )
        ),
        @ApiResponse(
                responseCode = "404",
                description = "Target Resource Not Found",
                content = @Content(
                        mediaType = "application/problem+json",
                        schema = @Schema(implementation = ProblemDetail.class),
                        examples = @ExampleObject(
                                name = "NotFound",
                                value = """
                                        {
                                          "type": "https://bloodbank.example.com/errors/not-found",
                                          "title": "Resource Not Found",
                                          "status": 404,
                                          "detail": "Donor ID 'DNR-9999' not found.",
                                          "instance": "/api/v1/donors/DNR-9999",
                                          "correlationId": "e5f6a7b8",
                                          "timestampUtc": "2026-12-16T06:15:00Z"
                                        }
                                        """
                        )
                )
        ),
        @ApiResponse(
                responseCode = "422",
                description = "Clinical or Domain Business Rule Violation",
                content = @Content(
                        mediaType = "application/problem+json",
                        schema = @Schema(implementation = ProblemDetail.class),
                        examples = @ExampleObject(
                                name = "CooldownActive",
                                value = """
                                        {
                                          "type": "https://bloodbank.example.com/errors/business-rule-violation",
                                          "title": "Business Rule Violation",
                                          "status": 422,
                                          "detail": "Donor 'DNR-1003' is in 90-day cooldown until 2027-03-16.",
                                          "instance": "/api/v1/donors/DNR-1003/donations",
                                          "correlationId": "c9d0e1f2",
                                          "timestampUtc": "2026-12-16T06:15:00Z"
                                        }
                                        """
                        )
                )
        )
})
public @interface ApiErrorResponses {
}