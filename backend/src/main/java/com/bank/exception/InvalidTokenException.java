package com.bank.exception;

/**
 * Exception thrown when a JWT token is invalid, expired, or malformed.
 */
public class InvalidTokenException extends AuthenticationException {
    public InvalidTokenException(String message) {
        super(message);
    }
}