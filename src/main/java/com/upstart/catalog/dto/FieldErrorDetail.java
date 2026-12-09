package com.upstart.catalog.dto;

/**
 * Represents an individual Bean Validation field error in JSON responses.
 */
public record FieldErrorDetail(
        String field,
        String message) {
}
