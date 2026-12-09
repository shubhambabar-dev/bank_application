package com.bank.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.context.annotation.Lazy;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Column(name = "password_hash_version")
    @JsonIgnore
    private String passwordHashVersion = "bcrypt"; // "plain" for legacy, "bcrypt" for hashed

    private String dob;
    private Long contact;
    private int age;
    private String gender;

    @Enumerated(EnumType.STRING)
    private Role role; // Role.CUSTOMER or Role.ADMIN

    private String status; // "ACTIVE" or "INACTIVE"

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Account account;

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPasswordHashVersion() { return passwordHashVersion; }
    public void setPasswordHashVersion(String passwordHashVersion) { this.passwordHashVersion = passwordHashVersion; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public Long getContact() { return contact; }
    public void setContact(Long contact) { this.contact = contact; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}