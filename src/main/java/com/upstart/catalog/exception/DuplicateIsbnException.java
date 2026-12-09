package com.upstart.catalog.exception;

/**
 * Thrown when attempting to create a book with an ISBN that already exists in the catalog.
 */
public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn) {
        super("A book with ISBN " + isbn + " already exists");
    }
}
