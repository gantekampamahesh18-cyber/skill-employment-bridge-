package com.skillbridge.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "activity_notices")
public class ActivityNotice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long accountId;
    @Column(length=1000) public String message;
    public boolean readFlag;
    public long createdAt;
}
