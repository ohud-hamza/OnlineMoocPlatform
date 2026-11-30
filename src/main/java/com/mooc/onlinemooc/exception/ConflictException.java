package com.mooc.onlinemooc.exception;

/**
 * Thrown when a request conflicts with the current state of a record.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
