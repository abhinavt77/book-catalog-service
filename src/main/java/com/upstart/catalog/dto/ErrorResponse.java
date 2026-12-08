package com.upstart.catalog.dto;

import java.time.Instant;

/**
 * Standard JSON error DTO returned by the global exception handler.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        Instant timestamp) {
}
