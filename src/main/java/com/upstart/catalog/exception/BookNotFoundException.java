package com.upstart.catalog.exception;

/**
 * Thrown when a requested book cannot be found in the catalog.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " was not found");
    }
}
