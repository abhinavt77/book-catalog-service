package com.upstart.catalog.exception;

/**
 * Thrown when a requested book state transition is not permitted (e.g. borrowing an unavailable book).
 */
public class BookUnavailableException extends RuntimeException {

    public BookUnavailableException(String message) {
        super(message);
    }
}
