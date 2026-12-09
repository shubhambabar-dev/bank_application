package com.bank.exception;

/**
 * Exception thrown when required authentication token is missing.
 */
public class MissingTokenException extends AuthenticationException {
    public MissingTokenException(String message) {
        super(message);
    }
}