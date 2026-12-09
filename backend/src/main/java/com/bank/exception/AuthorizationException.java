package com.bank.exception;

/**
 * Exception thrown when the authenticated user lacks permission to access a resource.
 * Used for role-based authorization checks.
 */
public class AuthorizationException extends RuntimeException {
    public AuthorizationException(String message) {
        super(message);
    }
}