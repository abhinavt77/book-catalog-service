package com.upstart.catalog.dto;

import java.time.Instant;

/**
 * Public DTO representing the health/status of the service.
 */
public record ServiceStatusResponse(
        String status,
        String service,
        Instant timestamp) {
}
