package com.bank.exception;

/**
 * Exception thrown when a business rule violation occurs.
 * Includes: insufficient balance, invalid amounts, invalid account type, etc.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}