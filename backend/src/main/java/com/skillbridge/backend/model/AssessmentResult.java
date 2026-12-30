package com.skillbridge.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "assessment_results")
public class AssessmentResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long accountId;
    public String skill;
    public int score;
    public int total;
    public long createdAt;
}
