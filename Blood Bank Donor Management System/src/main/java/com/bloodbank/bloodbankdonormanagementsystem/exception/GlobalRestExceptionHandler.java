package com.bloodbank.bloodbankdonormanagementsystem.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

// [CONCEPT: Global Exception Handling] Centralizes RFC 7807 ProblemDetail responses and HTTP status mapping.
@RestControllerAdvice
public class GlobalRestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalRestExceptionHandler.class);
    private final Clock clock;

    public GlobalRestExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .sorted()
                .toList();

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                String.join("; ", violations),
                "https://bloodbank.example.com/errors/validation-failed",
                request
        );
        problem.setProperty("errors", violations);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<String> violations = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .sorted()
                .toList();

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Constraint Violation",
                String.join("; ", violations),
                "https://bloodbank.example.com/errors/constraint-violation",
                request
        );
        problem.setProperty("errors", violations);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Malformed Request Payload",
                "Request body is missing or contains invalid JSON syntax/types.",
                "https://bloodbank.example.com/errors/malformed-json",
                request
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Invalid Request Argument",
                ex.getMessage(),
                "https://bloodbank.example.com/errors/invalid-argument",
                request
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.NOT_FOUND,
                "Resource Not Found",
                ex.getMessage(),
                "https://bloodbank.example.com/errors/not-found",
                request
        );
    }

    @ExceptionHandler({DonorIneligibleException.class, IncompatibleBloodUnitException.class})
    public ProblemDetail handleDomainRuleViolation(BloodBankException ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Business Rule Violation",
                ex.getMessage(),
                "https://bloodbank.example.com/errors/business-rule-violation",
                request
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleStateConflict(IllegalStateException ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.CONFLICT,
                "Resource State Conflict",
                ex.getMessage(),
                "https://bloodbank.example.com/errors/state-conflict",
                request
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return buildProblem(
                status,
                status.getReasonPhrase(),
                ex.getReason() != null ? ex.getReason() : status.getReasonPhrase(),
                "https://bloodbank.example.com/errors/" + status.value(),
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedError(Exception ex, HttpServletRequest request) {
        ProblemDetail problem = buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected system error occurred. Provide the correlationId to support.",
                "https://bloodbank.example.com/errors/internal-error",
                request
        );
        log.error("correlationId={} path={} unexpectedError={}",
                problem.getProperties().get("correlationId"), request.getRequestURI(), ex.getMessage(), ex);
        return problem;
    }

    @ExceptionHandler({
            org.springframework.orm.ObjectOptimisticLockingFailureException.class,
            org.springframework.dao.DataIntegrityViolationException.class
    })
    public ProblemDetail handleConcurrencyOrConstraintConflict(Exception ex, HttpServletRequest request) {
        return buildProblem(
                HttpStatus.CONFLICT,
                "Concurrent Modification or Constraint Conflict",
                "The target blood unit was already claimed or modified by another concurrent transaction, or violated a database uniqueness constraint.",
                "https://bloodbank.example.com/errors/concurrency-conflict",
                request
        );
    }

    private ProblemDetail buildProblem(
            HttpStatus status,
            String title,
            String detail,
            String typeUri,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(typeUri));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("correlationId", UUID.randomUUID().toString().substring(0, 8));
        problem.setProperty("timestampUtc", Instant.now(clock).toString());
        return problem;
    }
}