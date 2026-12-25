package com.skillpath.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized API error response payload returned by GlobalExceptionHandler.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
) {
    public ApiErrorResponse(int status, String error, String message, String path) {
        this(Instant.now(), status, error, message, path, null);
    }
}
