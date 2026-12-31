package com.lynk.backend.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 255, unique = true) private String email;
    @Column(nullable = false, length = 50) private String username;
    @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
    @Column(nullable = false, length = 20) private String role = "USER";
    @Column(name = "is_anonymized", nullable = false) private boolean anonymized = false;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected User() {}
    public User(String email, String username, String passwordHash) { this.email = email; this.username = username; this.passwordHash = passwordHash; }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isAnonymized() { return anonymized; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setUsername(String username) { this.username = username; }
    public void setAnonymized(boolean anonymized) { this.anonymized = anonymized; }
}
