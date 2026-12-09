package com.upstart.catalog.service;

import com.upstart.catalog.exception.BookUnavailableException;
import com.upstart.catalog.exception.DuplicateIsbnException;
import com.upstart.catalog.model.Book;
import java.time.LocalDate;
import java.util.Collection;
import org.springframework.stereotype.Service;

/**
 * Encapsulates catalog business rules such as ISBN uniqueness and loan eligibility.
 */
@Service
public class CatalogPolicyService {

    public String normalizeIsbn(String isbn) {
        return isbn.trim();
    }

    public void ensureIsbnUnique(String normalizedIsbn, Collection<Book> existingBooks) {
        boolean duplicate = existingBooks.stream()
                .anyMatch(book -> book.getIsbn().equalsIgnoreCase(normalizedIsbn));
        if (duplicate) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }
    }

    public void ensureCanBorrow(Book book) {
        if (!book.isAvailable()) {
            throw new BookUnavailableException("Book with id " + book.getId() + " is currently unavailable");
        }
    }

    public void ensureCanReturn(Book book) {
        if (book.isAvailable()) {
            throw new BookUnavailableException("Book with id " + book.getId() + " is not currently borrowed");
        }
    }

    public LocalDate calculateDueDate(int loanDays) {
        return LocalDate.now().plusDays(loanDays);
    }
}
