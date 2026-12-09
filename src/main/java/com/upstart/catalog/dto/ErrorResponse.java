package com.upstart.catalog.dto;

import java.time.Instant;
import java.util.List;

/**
 * Standard JSON error DTO returned by the global exception handler.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        List<FieldErrorDetail> fieldErrors) {
}
