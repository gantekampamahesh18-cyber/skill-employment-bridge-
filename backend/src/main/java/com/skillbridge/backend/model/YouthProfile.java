package com.skillbridge.backend.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "youth_profiles")
public class YouthProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Full name is required")
    @Column(nullable = false)
    private String fullName;

    @NotNull(message = "Age is required")
    @Min(value = 16, message = "Age must be at least 16")
    @Max(value = 60, message = "Age must not exceed 60")
    @Column(nullable = false)
    private Integer age;

    @NotBlank(message = "Education is required")
    @Column(nullable = false)
    private String education;

    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Column(nullable = false, unique = true)
    private String email;
    @Column
private String fieldOfStudy;

@Column
private String institution;

@Column
private Integer graduationYear;

@Column
private String experienceLevel = "Fresher";

@Column
private String preferredJobRole;

@Column
private String employmentStatus = "Seeking employment";

    @ManyToMany
    @JoinTable(
        name = "youth_skills",
        joinColumns = @JoinColumn(name = "youth_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> skills = new HashSet<>();

    public YouthProfile() {
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public void setSkills(Set<Skill> skills) {
        this.skills = skills;
    }
    public String getFieldOfStudy() {
    return fieldOfStudy;
}

public void setFieldOfStudy(String fieldOfStudy) {
    this.fieldOfStudy = fieldOfStudy;
}

public String getInstitution() {
    return institution;
}

public void setInstitution(String institution) {
    this.institution = institution;
}

public Integer getGraduationYear() {
    return graduationYear;
}

public void setGraduationYear(Integer graduationYear) {
    this.graduationYear = graduationYear;
}

public String getExperienceLevel() {
    return experienceLevel;
}

public void setExperienceLevel(String experienceLevel) {
    this.experienceLevel = experienceLevel;
}

public String getPreferredJobRole() {
    return preferredJobRole;
}

public void setPreferredJobRole(String preferredJobRole) {
    this.preferredJobRole = preferredJobRole;
}

public String getEmploymentStatus() {
    return employmentStatus;
}

public void setEmploymentStatus(String employmentStatus) {
    this.employmentStatus = employmentStatus;
}
}
