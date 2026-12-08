package com.upstart.catalog.dto;

import com.upstart.catalog.model.Book;

/**
 * Public API response DTO for a book.
 * Exposes only client-facing fields and omits internal entity metadata.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        int publishedYear,
        boolean available) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedYear(),
                book.isAvailable());
    }
}
