package com.skillbridge.backend.model;
import jakarta.persistence.*;
@Entity @Table(name="job_applications", uniqueConstraints=@UniqueConstraint(columnNames={"account_id","job_id"}))
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="account_id",nullable=false) public Long accountId;
 @Column(name="job_id",nullable=false) public Long jobId;
 public String status;
 public long createdAt;
}
