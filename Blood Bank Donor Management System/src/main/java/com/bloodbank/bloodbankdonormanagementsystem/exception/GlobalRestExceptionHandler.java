package com.bloodbank.bloodbankdonormanagementsystem.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalRestExceptionHandler {

    private final Clock clock;

    public GlobalRestExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildProblem(HttpStatus.BAD_REQUEST, "Validation Failed", detail,
                "https://bloodbank.example.com/errors/validation-failed", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Invalid Request Argument", ex.getMessage(),
                "https://bloodbank.example.com/errors/invalid-argument", request);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(),
                "https://bloodbank.example.com/errors/not-found", request);
    }

    @ExceptionHandler({DonorIneligibleException.class, IncompatibleBloodUnitException.class})
    public ProblemDetail handleDomainRuleViolation(BloodBankException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, "Business Rule Violation", ex.getMessage(),
                "https://bloodbank.example.com/errors/business-rule-violation", request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleStateConflict(IllegalStateException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.CONFLICT, "Resource State Conflict", ex.getMessage(),
                "https://bloodbank.example.com/errors/state-conflict", request);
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