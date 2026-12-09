package com.upstart.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.upstart.catalog.dto.BookResponse;
import com.upstart.catalog.dto.BorrowBookRequest;
import com.upstart.catalog.dto.BorrowReceiptResponse;
import com.upstart.catalog.dto.CreateBookRequest;
import com.upstart.catalog.exception.BookUnavailableException;
import com.upstart.catalog.exception.DuplicateIsbnException;
import com.upstart.catalog.service.BookCatalogService;
import com.upstart.catalog.service.CatalogPolicyService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookCatalogServiceTest {

    private BookCatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new BookCatalogService(new CatalogPolicyService());
    }

    @Test
    void createRejectsDuplicateIsbn() {
        CreateBookRequest duplicate = new CreateBookRequest(
                "Clean Code Duplicate",
                "Robert C. Martin",
                "978-0132350884",
                2008,
                true);

        assertThrows(DuplicateIsbnException.class, () -> catalogService.create(duplicate));
    }

    @Test
    void borrowAndReturnUpdateAvailabilityAndComputeDueDate() {
        BorrowReceiptResponse receipt =
                catalogService.borrowBook(1L, new BorrowBookRequest("reader@example.com", 14));

        assertEquals(1L, receipt.bookId());
        assertEquals(14, receipt.loanDays());
        assertEquals(LocalDate.now().plusDays(14), receipt.dueDate());
        assertFalse(catalogService.findById(1L).available());

        assertThrows(
                BookUnavailableException.class,
                () -> catalogService.borrowBook(1L, new BorrowBookRequest("other@example.com", 7)));

        BookResponse returned = catalogService.returnBook(1L);
        assertTrue(returned.available());
    }
}
