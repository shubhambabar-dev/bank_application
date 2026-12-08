package com.bank.service;

import com.bank.dto.AuthResponse;
import com.bank.dto.CreateRequest;
import com.bank.dto.LoginRequest;
import com.bank.dto.UserResponse;
import com.bank.entity.User;

/**
 * Authentication service handling login, registration, token refresh, and logout.
 * Separated from BankService to follow single responsibility principle.
 */
public interface AuthService {

    /**
     * Register a new customer account.
     */
    User register(CreateRequest request);

    /**
     * Authenticate customer and return access token.
     * Refresh token is set via HttpOnly cookie by the controller.
     */
    AuthResponse login(String email, String password);

    /**
     * Authenticate admin and return access token.
     */
    AuthResponse adminLogin(String email, String password);

    /**
     * Create a refresh token for a user (for HttpOnly cookie).
     */
    String createRefreshTokenForUser(User user);

    /**
     * Rotate refresh token: validate old token, issue new access + refresh tokens.
     */
    TokenService.TokenRotationResult rotateRefreshToken(String refreshToken);

    /**
     * Revoke/clear refresh token (logout).
     */
    void revokeRefreshToken(String refreshToken);

    /**
     * Get access token expiry in milliseconds.
     */
    Long getAccessTokenExpiryMs();

    /**
     * Create safe UserResponse from User entity.
     */
    UserResponse createUserResponse(User user);

    /**
     * Get user by email.
     */
    User getUserByEmail(String email);
}