package com.bank.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralized exception handler for the banking backend.
 * Provides consistent, safe JSON error responses.
 * Never exposes stack traces, SQL details, or internal implementation details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ============================================================
    // AUTHENTICATION EXCEPTIONS
    // ============================================================

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problem.setTitle("Unauthorized");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            // Fallback if URI is malformed
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ProblemDetail> handleInvalidTokenException(
            InvalidTokenException ex, HttpServletRequest request) {

        log.warn("Authentication failed for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication failed");
        problem.setTitle("Unauthorized");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    @ExceptionHandler(MissingTokenException.class)
    public ResponseEntity<ProblemDetail> handleMissingTokenException(
            MissingTokenException ex, HttpServletRequest request) {

        log.warn("Missing authentication token for {}", request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication required");
        problem.setTitle("Unauthorized");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    // ============================================================
    // SECURITY EXCEPTIONS (Spring Security)
    // ============================================================

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentialsException(
            BadCredentialsException ex, HttpServletRequest request) {

        // Use generic message to prevent user enumeration
        log.warn("Authentication failed for {} from {}: invalid credentials",
                request.getRequestURI(), request.getRemoteAddr());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        problem.setTitle("Unauthorized");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleSpringAuthenticationException(
            org.springframework.security.core.AuthenticationException ex, HttpServletRequest request) {

        log.warn("Authentication error for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication failed");
        problem.setTitle("Unauthorized");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {

        log.warn("Access denied for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Access denied");
        problem.setTitle("Forbidden");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    // ============================================================
    // RESOURCE NOT FOUND EXCEPTIONS
    // ============================================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {

        log.debug("Resource not found for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Not Found");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    // ============================================================
    // BUSINESS EXCEPTIONS
    // ============================================================

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {

        log.debug("Business rule violation for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Bad Request");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    // ============================================================
    // DUPLICATE RESOURCE EXCEPTIONS
    // ============================================================

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateUserException(
            DuplicateUserException ex, HttpServletRequest request) {

        log.debug("Duplicate user attempt for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Username already exists");
        problem.setTitle("Conflict");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    // ============================================================
    // AUTHORIZATION EXCEPTIONS
    // ============================================================

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ProblemDetail> handleAuthorizationException(
            AuthorizationException ex, HttpServletRequest request) {

        log.debug("Authorization failed for {}: {}", request.getRequestURI(), ex.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Access denied");
        problem.setTitle("Forbidden");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    // ============================================================
    // VALIDATION EXCEPTIONS (Jakarta Bean Validation)
    // ============================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        log.debug("Validation failed for {}: {}", request.getRequestURI(), errors);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                String.join("; ", errors)
        );
        problem.setTitle("Validation Error");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    // ============================================================
    // FALLBACK HANDLERS
    // ============================================================

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(
            NoHandlerFoundException ex, HttpServletRequest request) {

        log.debug("No handler found for {}", request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "API endpoint not found");
        problem.setTitle("Not Found");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception ex, HttpServletRequest request) {

        // Log full error for debugging, but return generic message to client
        log.error("Unexpected error for {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred"
        );
        problem.setTitle("Internal Server Error");
        try {
            problem.setInstance(URI.create(request.getRequestURI()));
        } catch (Exception e) {
            problem.setInstance(URI.create("/"));
        }
        problem.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }
}