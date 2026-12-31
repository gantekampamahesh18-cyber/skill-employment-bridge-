package com.skillbridge.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity @Table(name="student_documents")
public class StudentDocument {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public Long accountId;
    @Column(nullable=false,length=30) public String type;
    @Column(nullable=false,length=160) public String title;
    @Column(length=160) public String issuer;
    @Column(name="document_year") public Integer year;
    @Column(length=1000) public String notes;
    @Column(nullable=false,length=30) public String imageType;
    @JdbcTypeCode(SqlTypes.LONGVARBINARY) @Column(nullable=false,length=3145728) public byte[] image;
    @Column(nullable=false) public long updatedAt;
}
