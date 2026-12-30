package com.skillbridge.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "login_sessions")
public class LoginSession {
    @Id @Column(length = 64)
    public String tokenHash;
    @Column(nullable = false)
    public Long accountId;
    @Column(nullable = false)
    public long expiresAt;
}
