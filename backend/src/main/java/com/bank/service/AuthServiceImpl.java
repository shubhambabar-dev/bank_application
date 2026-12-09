package com.bank.service;

import com.bank.dto.AuthResponse;
import com.bank.dto.CreateRequest;
import com.bank.dto.LoginRequest;
import com.bank.dto.UserResponse;
import com.bank.entity.Account;
import com.bank.entity.AccountType;
import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.exception.AuthenticationException;
import com.bank.exception.BusinessException;
import com.bank.exception.DuplicateUserException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.BankRepository;
import com.bank.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Implementation of authentication service.
 * Handles registration, login, token refresh, and logout.
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {


    private final UserRepository userRepository;

    private final BankRepository bankRepository;

    private final PasswordEncoder passwordEncoder;

    private final TokenService tokenService;

    public AuthServiceImpl(UserRepository userRepository, BankRepository bankRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.bankRepository = bankRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    private String getCurrentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public User register(CreateRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateUserException("Username already exists.");
        }
        User newUser = new User();
        // Force CUSTOMER role for public registration - admins must be created separately
        newUser.setRole(Role.CUSTOMER);
        newUser.setEmail(request.getEmail());
        newUser.setAge(request.getAge());
        newUser.setContact(request.getContact());
        newUser.setFullName(request.getFullName());
        newUser.setGender(request.getGender());

        // Hash password with BCrypt
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setPasswordHashVersion("bcrypt");

        // Handle sequential Account generation
        Long maxAccNo = bankRepository.findAll().stream()
                .map(Account::getAccno)
                .max(Long::compare)
                .orElse(501011223340L);

        Account account = new Account();
        account.setBalance(0.0);
        account.setAccountType(request.getAccountType());
        account.setAccno(maxAccNo + 1);
        account.setUser(newUser);
        newUser.setAccount(account);

        return userRepository.save(newUser);
    }

    @Override
    public AuthResponse login(String email, String password) {
        return doLogin(email, password, false);
    }

    @Override
    public AuthResponse adminLogin(String email, String password) {
        return doLogin(email, password, true);
    }

    private AuthResponse doLogin(String email, String password, boolean requireAdmin) {
        User user = getUserByEmail(email);

        boolean passwordValid;
        if ("bcrypt".equals(user.getPasswordHashVersion())) {
            passwordValid = passwordEncoder.matches(password, user.getPassword());
        } else {
            passwordValid = password.equals(user.getPassword());
        }

        if (!passwordValid) {
            throw new AuthenticationException("Invalid credentials.");
        }

        if (requireAdmin && !Role.ADMIN.equals(user.getRole())) {
            throw new AuthenticationException("Invalid credentials.");
        }

        // Upgrade legacy password to bcrypt on successful login
        if (!"bcrypt".equals(user.getPasswordHashVersion())) {
            user.setPassword(passwordEncoder.encode(password));
            user.setPasswordHashVersion("bcrypt");
            userRepository.save(user);
        }

        String accessToken = tokenService.createAccessToken(user, tokenService.getAccessTokenExpiryMs());

        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setExpiresIn(tokenService.getAccessTokenExpiryMs());
        response.setUser(createUserResponse(user));

        return response;
    }

    @Override
    public String createRefreshTokenForUser(User user) {
        return tokenService.createRefreshToken(user);
    }

    @Override
    public TokenService.TokenRotationResult rotateRefreshToken(String refreshToken) {
        // Stateless JWT refresh token validation
        tokenService.validateRefreshToken(refreshToken);
        String email = tokenService.getSubject(refreshToken);
        User user = getUserByEmail(email);

        String newAccessToken = tokenService.createAccessToken(user, tokenService.getAccessTokenExpiryMs());
        String newRefreshToken = tokenService.createRefreshToken(user);

        return new TokenService.TokenRotationResult(newAccessToken, newRefreshToken, user.getId().longValue(), user.getEmail());
    }

    @Override
    public void revokeRefreshToken(String refreshToken) {
        // Since it's stateless JWT, we cannot revoke directly.
        // Logout simply clears the client cookie.
    }

    @Override
    public Long getAccessTokenExpiryMs() {
        return tokenService.getAccessTokenExpiryMs();
    }

    @Override
    public UserResponse createUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setDob(user.getDob());
        response.setContact(user.getContact());
        response.setAge(user.getAge());
        response.setGender(user.getGender());
        response.setRole(user.getRole() != null ? user.getRole().name() : "CUSTOMER");

        if (user.getAccount() != null) {
            response.setAccno(user.getAccount().getAccno());
        }

        return response;
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }
}