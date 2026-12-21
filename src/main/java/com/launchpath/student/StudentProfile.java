package com.launchpath.student;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "clerk_user_id", nullable = false, unique = true, length = 255)
    private String clerkUserId;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(length = 180)
    private String school;

    @Column(name = "class_year", length = 40)
    private String classYear;

    @Column(length = 100)
    private String major;

    protected StudentProfile() {
    }

    public StudentProfile(String clerkUserId, String displayName) {
        this.clerkUserId = clerkUserId;
        this.displayName = displayName;
    }

    public void update(
            String displayName,
            String school,
            String classYear,
            String major) {
        this.displayName = displayName;
        this.school = school;
        this.classYear = classYear;
        this.major = major;
    }

    public UUID getId() {
        return id;
    }

    public String getClerkUserId() {
        return clerkUserId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSchool() {
        return school;
    }

    public String getClassYear() {
        return classYear;
    }

    public String getMajor() {
        return major;
    }
}
