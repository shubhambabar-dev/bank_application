package com.bank.exception;

/**
 * Base exception for authentication-related errors.
 * Used for invalid credentials, invalid/expired tokens.
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}