package com.skillbridge.backend.model;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
@Entity @Table(name="resume_drafts")
public class ResumeDraft {
    @Id public Long accountId;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR) public String summary;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR) public String experience;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR) public String projects;
}
