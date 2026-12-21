package com.launchpath.student;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, UUID> {

    Optional<StudentProfile> findByClerkUserId(String clerkUserId);
}
