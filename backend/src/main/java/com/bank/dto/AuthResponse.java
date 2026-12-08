package com.bank.dto;

/**
 * Authentication response DTO.
 * Contains the access token and safe user data.
 *
 * IMPORTANT: Refresh token is NOT included in JSON response.
 * It is set via HttpOnly cookie in the controller for security.
 */
public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long expiresIn; // Access token expiry in milliseconds from now
    private UserResponse user;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}