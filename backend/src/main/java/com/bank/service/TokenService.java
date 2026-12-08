package com.bank.service;

import com.bank.entity.User;

/**
 * Service for JWT access/refresh token creation and validation.
 * Refresh tokens are stateless (self-contained JWTs) sent via HttpOnly cookie.
 */
public interface TokenService {
    String createAccessToken(User user, Long expiresInMs);
    String createRefreshToken(User user);
    Long getAccessTokenExpiryMs();
    Long getRefreshTokenExpiryMs();
    void validateAccessToken(String token);
    void validateRefreshToken(String token);
    String getSubject(String token);
    String getRole(String token);
    String getUserId(String token);

    /**
     * Result of a refresh-token rotation: new access token + new refresh token.
     * Contains only non-secret identifiers needed by the controller.
     */
    record TokenRotationResult(String accessToken, String refreshToken, Long userId, String userEmail) {}
}