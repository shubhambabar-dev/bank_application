package com.bank.config;

import com.bank.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter that validates JWT access tokens from Authorization header
 * and sets up Spring Security authentication context.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final TokenService tokenService;

    public JwtAuthenticationFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        String requestUri = request.getRequestURI();
        String requestMethod = request.getMethod();

        try {
            // Validate token signature and expiry
            tokenService.validateAccessToken(token);

            // Extract claims
            String email = tokenService.getSubject(token);
            String role = tokenService.getRole(token);
            String userId = tokenService.getUserId(token);

            // Log successful token validation
            log.info("TOKEN VALID - Method: {}, URI: {}, User: {}, Role: {}, UserID: {}",
                    requestMethod, requestUri, email, role, userId);

            // Create authentication object
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            var authentication = new UsernamePasswordAuthenticationToken(
                    email, null, authorities
            );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Set in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (RuntimeException e) {
            // Log invalid/expired token
            log.warn("TOKEN INVALID - Method: {}, URI: {}, Error: {}",
                    requestMethod, requestUri, e.getMessage());
            // Invalid/expired token - don't set authentication, continue filter chain
            // Controller will handle 401 if endpoint requires auth
        } catch (Exception e) {
            log.error("UNEXPECTED ERROR - Method: {}, URI: {}, Error: {}",
                    requestMethod, requestUri, e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}