package com.mooc.onlinemooc.exception;

/**
 * Thrown when a requested record does not exist.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
