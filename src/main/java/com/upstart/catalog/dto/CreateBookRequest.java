package com.upstart.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating a new book entry in the catalog.
 */
public record CreateBookRequest(
        @NotBlank(message = "title must not be blank") String title,
        @NotBlank(message = "author must not be blank") String author,
        @NotBlank(message = "isbn must not be blank") String isbn,
        @Min(value = 1450, message = "publishedYear must be >= 1450")
        @Max(value = 2100, message = "publishedYear must be <= 2100")
        int publishedYear,
        Boolean available) {
}
