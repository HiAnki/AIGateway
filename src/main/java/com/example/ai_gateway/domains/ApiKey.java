package com.example.ai_gateway.domains;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "token_hash", nullable = false, unique = true, columnDefinition = "varchar(512)")
    public String tokenHash;

    @Column(name = "app_name", nullable = false)
    public String appName;

    @Column(name = "status", nullable = false)
    public String status;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    // null means the key never expires
    @Column(name = "expires_at", nullable = true)
    public Instant expiresAt;

    public boolean isExpired(Instant now) {
        return expiresAt != null && !now.isBefore(expiresAt);
    }
}
