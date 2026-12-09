package com.upstart.catalog.dto;

import java.time.LocalDate;

/**
 * Public response DTO confirming a book loan.
 */
public record BorrowReceiptResponse(
        Long bookId,
        String title,
        String borrowerEmail,
        int loanDays,
        LocalDate dueDate) {
}
