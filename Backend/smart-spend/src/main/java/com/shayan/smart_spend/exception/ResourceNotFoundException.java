package com.shayan.smart_spend.exception;

/**
 * Thrown when a record does not exist or belongs to another user.
 *
 * <p>The two cases are deliberately indistinguishable, so a caller can't find
 * out which IDs belong to someone else.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
