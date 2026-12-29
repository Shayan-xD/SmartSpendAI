package com.shayan.smart_spend.exception;

/**
 * Thrown when a record can't be saved because it would duplicate an existing one.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
