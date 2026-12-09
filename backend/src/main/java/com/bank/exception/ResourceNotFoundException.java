package com.bank.exception;

/**
 * Exception thrown when a requested resource (user, account, customer) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}