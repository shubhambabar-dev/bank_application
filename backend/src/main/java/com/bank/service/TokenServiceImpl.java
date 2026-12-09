package com.bank.service;

import com.bank.entity.User;
import com.bank.exception.InvalidTokenException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

/**
 * JWT token service implementation with stateless refresh tokens.
 * Refresh tokens are self-contained JWTs with "type": "refresh" claim.
 * They are sent via HttpOnly cookie and validated on refresh endpoint.
 */
@Service
public class TokenServiceImpl implements TokenService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-token-expiry-ms:3600000}")
    private long accessTokenExpiryMs;

    @Value("${jwt.refresh-token-expiry-ms:604800000}")
    private long refreshTokenExpiryMs;

    @Value("${jwt.issuer:bank-app}")
    private String issuer;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    @Override
    public String createAccessToken(User user, Long expiresInMs) {
        long expiry = expiresInMs != null ? expiresInMs : accessTokenExpiryMs;
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiry);

        return Jwts.builder()
                .subject(user.getEmail())
                .issuer(issuer)
                .claim("role", user.getRole().name())
                .claim("userId", user.getId())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    @Override
    public String createRefreshToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpiryMs);

        // Generate a unique ID for this refresh token (for identification)
        String tokenId = UUID.randomUUID().toString();

        return Jwts.builder()
                .subject(user.getEmail())
                .issuer(issuer)
                .claim("type", "refresh")
                .claim("userId", user.getId())
                .id(tokenId) // JWT ID for tracking
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    @Override
    public Long getAccessTokenExpiryMs() {
        return accessTokenExpiryMs;
    }

    @Override
    public Long getRefreshTokenExpiryMs() {
        return refreshTokenExpiryMs;
    }

    @Override
    public void validateAccessToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid access token");
        }
    }

    @Override
    public void validateRefreshToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // Verify it's a refresh token
            String type = claims.get("type", String.class);
            if (!"refresh".equals(type)) {
                throw new InvalidTokenException("Invalid token type");
            }
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid refresh token");
        }
    }

    @Override
    public String getSubject(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    @Override
    public String getRole(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    @Override
    public String getUserId(String token) {
        Object userIdObj = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("userId");
        return String.valueOf(userIdObj);
    }
}