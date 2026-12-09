package com.bank.controller;

import com.bank.dto.AuthResponse;
import com.bank.dto.CreateRequest;
import com.bank.dto.LoginRequest;
import com.bank.entity.User;
import com.bank.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication controller handling all auth endpoints.
 * Separated from BankController to follow single responsibility principle.
 *
 * Cookie settings for refresh token (from application.properties):
 * - HttpOnly: true (prevents XSS access)
 * - Secure: true in production, false in dev
 * - SameSite: Lax in production, None in dev
 * - Path: /api/bank/refresh (restricted to refresh endpoint)
 */
@RestController
@RequestMapping("/api/bank/auth")
@Validated
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    @Value("${refresh-cookie.name}")
    private String refreshCookieName;

    @Value("${refresh-cookie.same-site}")
    private String refreshCookieSameSite;

    @Value("${refresh-cookie.secure}")
    private boolean refreshCookieSecure;

    @Value("${refresh-cookie.http-only:true}")
    private boolean refreshCookieHttpOnly;

    @Value("${refresh-cookie.path:/api/bank/refresh}")
    private String refreshCookiePath;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/customer/register")
    public ResponseEntity<?> register(@RequestBody CreateRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {
        try {
            AuthResponse authResponse = authService.login(request.getEmail(), request.getPassword());

            User user = authService.getUserByEmail(request.getEmail());
            String refreshToken = authService.createRefreshTokenForUser(user);

            setRefreshTokenCookie(response, refreshToken);

            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {
        try {
            AuthResponse authResponse = authService.adminLogin(request.getEmail(), request.getPassword());

            User user = authService.getUserByEmail(request.getEmail());
            String refreshToken = authService.createRefreshTokenForUser(user);

            setRefreshTokenCookie(response, refreshToken);

            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "${refresh-cookie.name:refreshToken}", required = false) String refreshToken,
            HttpServletResponse response) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401).body("Refresh token missing");
        }

        try {
            var result = authService.rotateRefreshToken(refreshToken);

            setRefreshTokenCookie(response, result.refreshToken());

            AuthResponse authResponse = new AuthResponse();
            authResponse.setAccessToken(result.accessToken());
            authResponse.setExpiresIn(authService.getAccessTokenExpiryMs());

            User user = authService.getUserByEmail(result.userEmail());
            authResponse.setUser(authService.createUserResponse(user));

            return ResponseEntity.ok(authResponse);

        } catch (Exception e) {
            clearRefreshTokenCookie(response);
            return ResponseEntity.status(401).body("Invalid refresh token: " + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(name = "${refresh-cookie.name:refreshToken}", required = false) String refreshToken,
            HttpServletResponse response) {

        try {
            if (refreshToken != null && !refreshToken.isBlank()) {
                authService.revokeRefreshToken(refreshToken);
            }
        } catch (Exception e) {
            // Ignore errors during logout - still clear cookie
        } finally {
            clearRefreshTokenCookie(response);
        }

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    // ==================== COOKIE HELPERS ====================

    /**
     * Helper to set refresh token as HttpOnly cookie.
     * Cookie path restricted to /api/bank/refresh for security.
     */
    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie(refreshCookieName, refreshToken);
        cookie.setHttpOnly(refreshCookieHttpOnly);
        cookie.setSecure(refreshCookieSecure);
        cookie.setPath(refreshCookiePath);

            if ("None".equalsIgnoreCase(refreshCookieSameSite)) {
            cookie.setAttribute("SameSite", "None");
        } else if ("Lax".equalsIgnoreCase(refreshCookieSameSite)) {
            cookie.setAttribute("SameSite", "Lax");
        } else {
            cookie.setAttribute("SameSite", "Strict");
        }

        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        log.info("Refresh token cookie set - Name: {}, HttpOnly: {}, Secure: {}, SameSite: {}, Path: {}, MaxAge: {}s",
                refreshCookieName, refreshCookieHttpOnly, refreshCookieSecure, refreshCookieSameSite,
                refreshCookiePath, cookie.getMaxAge());
    }

    /**
     * Clear refresh token cookie (expire immediately).
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(refreshCookieName, "");
        cookie.setHttpOnly(refreshCookieHttpOnly);
        cookie.setSecure(refreshCookieSecure);
        cookie.setPath(refreshCookiePath);
        cookie.setMaxAge(0);

        if ("None".equalsIgnoreCase(refreshCookieSameSite)) {
            cookie.setAttribute("SameSite", "None");
        } else if ("Lax".equalsIgnoreCase(refreshCookieSameSite)) {
            cookie.setAttribute("SameSite", "Lax");
        }

        response.addCookie(cookie);
        log.info("Refresh token cookie cleared - Name: {}", refreshCookieName);
    }
}