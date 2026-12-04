package com.expensetracker.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(unique = true)
    private String email;

    private String phone;
    @Column(name = "password_hash")
    private String password;

    @Column(name = "reset_token_hash")
    private String resetTokenHash;

    @Column(name = "reset_token_expiry")
    private java.time.Instant resetTokenExpiry;

    public String getResetTokenHash() { return resetTokenHash; }
    public void setResetTokenHash(String hash) { this.resetTokenHash = hash; }

    public java.time.Instant getResetTokenExpiry() { return resetTokenExpiry; }
    public void setResetTokenExpiry(java.time.Instant expiry) { this.resetTokenExpiry = expiry; }

    public User() {}

    public User(String fullName, String email, String phone, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

