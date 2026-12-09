package com.upstart.catalog.model;

import java.time.Instant;

/**
 * Internal domain entity representing a book stored by the service.
 * Includes internal-only fields (acquisition cost, supplier notes, active borrower email)
 * that are intentionally excluded from public API DTOs.
 */
public class Book {

    private final Long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final int publishedYear;
    private boolean available;
    private String borrowerEmail;
    private final int internalCostCents;
    private final String supplierNotes;
    private final Instant createdAt;

    public Book(
            Long id,
            String title,
            String author,
            String isbn,
            int publishedYear,
            boolean available,
            int internalCostCents,
            String supplierNotes,
            Instant createdAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.available = available;
        this.internalCostCents = internalCostCents;
        this.supplierNotes = supplierNotes;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPublishedYear() {
        return publishedYear;
    }

    public boolean isAvailable() {
        return available;
    }

    public void markBorrowed(String borrowerEmail) {
        this.available = false;
        this.borrowerEmail = borrowerEmail;
    }

    public void markReturned() {
        this.available = true;
        this.borrowerEmail = null;
    }

    public String getBorrowerEmail() {
        return borrowerEmail;
    }

    public int getInternalCostCents() {
        return internalCostCents;
    }

    public String getSupplierNotes() {
        return supplierNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
