package com.training.backendtesting.dto;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String message) {
}
