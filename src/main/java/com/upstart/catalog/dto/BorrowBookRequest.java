package com.upstart.catalog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Validated request body DTO for borrowing a book from the catalog.
 */
public record BorrowBookRequest(
        @NotBlank(message = "borrowerEmail must not be blank")
        @Email(message = "borrowerEmail must be a valid email address")
        String borrowerEmail,

        @NotNull(message = "days must not be null")
        @Min(value = 1, message = "days must be at least 1")
        @Max(value = 30, message = "days must not exceed 30")
        Integer days) {
}
