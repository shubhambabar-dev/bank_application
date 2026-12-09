package com.bank.entity;

/**
 * User role for authentication and authorization.
 * Used by Spring Security's @PreAuthorize annotations.
 */
public enum Role {
    CUSTOMER,
    ADMIN
}