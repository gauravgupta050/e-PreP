package com.examprep.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "refresh_tokens")
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64) private String tokenHash;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(nullable = false) private boolean revoked = false;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    public User getUser() { return user; }
    public void setUser(User u) { this.user = u; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String h) { this.tokenHash = h; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant e) { this.expiresAt = e; }
    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean r) { this.revoked = r; }
    public boolean isExpired() { return expiresAt.isBefore(Instant.now()); }
}
