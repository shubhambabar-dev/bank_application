package com.bank.exception;

/**
 * Exception thrown when user registration fails because the email already exists.
 */
public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException(String message) {
        super(message);
    }
}