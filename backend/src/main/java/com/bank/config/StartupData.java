package com.bank.config;

import com.bank.entity.Account;
import com.bank.entity.AccountType;
import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.repository.BankRepository;
import com.bank.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Creates default admin user and dummy records on application startup.
 * Credentials are loaded from application.properties with environment variable overrides.
 */
@Configuration
public class StartupData {

    private static final Logger log = LoggerFactory.getLogger(StartupData.class);

    @Value("${spring.security.user.name}")
    private String adminUsername;

    @Value("${spring.security.user.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            // Create default admin user if not exists
            if (userRepository.findByEmail(adminUsername).isEmpty()) {
                User adminUser = new User();
                adminUser.setEmail(adminUsername);
                adminUser.setPassword(passwordEncoder.encode(adminPassword));
                adminUser.setPasswordHashVersion("bcrypt");
                adminUser.setFullName("Sagar Babar");
                adminUser.setAge(30);
                adminUser.setContact(8888888888L);
                adminUser.setGender("Male");
                adminUser.setRole(Role.ADMIN);
                adminUser.setStatus("ACTIVE");

                // Create account for admin
                Account adminAccount = new Account();
                adminAccount.setAccno(501000000001L);
                adminAccount.setBalance(50000.0);
                adminAccount.setAccountType(AccountType.SAVING);
                adminAccount.setUser(adminUser);

                adminUser.setAccount(adminAccount);

                User savedAdmin = userRepository.save(adminUser);
                log.info("Default admin user created: {} with role: {} and account: {}",
                        savedAdmin.getEmail(), savedAdmin.getRole(), savedAdmin.getAccount().getAccno());
            } else {
                log.info("Default admin user already exists: {}", adminUsername);
            }

            log.info("Default data initialization complete.");
        };
    }

}