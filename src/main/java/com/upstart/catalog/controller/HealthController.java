package com.upstart.catalog.controller;

import com.upstart.catalog.dto.ServiceStatusResponse;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight health-check endpoint returning service status as a JSON DTO.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final String serviceName;

    public HealthController(@Value("${spring.application.name:book-catalog-service}") String serviceName) {
        this.serviceName = serviceName;
    }

    @GetMapping("/health")
    public ServiceStatusResponse health() {
        return new ServiceStatusResponse("UP", serviceName, Instant.now());
    }
}
