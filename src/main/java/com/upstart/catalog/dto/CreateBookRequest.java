package com.upstart.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Validated request body DTO for creating a new book entry in the catalog.
 */
public record CreateBookRequest(
        @NotBlank(message = "title must not be blank")
        @Size(min = 1, max = 120, message = "title must be at most 120 characters")
        String title,

        @NotBlank(message = "author must not be blank")
        @Size(min = 2, max = 80, message = "author must be between 2 and 80 characters")
        String author,

        @NotBlank(message = "isbn must not be blank")
        @Pattern(regexp = "^[0-9-]{10,17}$", message = "isbn must be 10-17 digits or hyphens")
        String isbn,

        @NotNull(message = "publishedYear must not be null")
        @Min(value = 1450, message = "publishedYear must be >= 1450")
        @Max(value = 2100, message = "publishedYear must be <= 2100")
        Integer publishedYear,

        Boolean available) {
}
