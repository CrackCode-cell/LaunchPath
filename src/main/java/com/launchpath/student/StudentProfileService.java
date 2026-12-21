package com.launchpath.student;

import com.launchpath.student.dto.StudentProfileRequest;
import com.launchpath.student.dto.StudentProfileResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class StudentProfileService {

    private final StudentProfileRepository repository;

    public StudentProfileService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String clerkUserId) {
        return repository.findByClerkUserId(clerkUserId)
                .map(profile -> toResponse(clerkUserId, profile))
                .orElseGet(() -> new StudentProfileResponse(
                        clerkUserId, null, null, null, null));
    }

    @Transactional
    public StudentProfileResponse saveProfile(
            String clerkUserId,
            StudentProfileRequest request) {

        String displayName = request.displayName().trim();
        String school = cleanOptional(request.school());
        String classYear = normalizeClassYear(request.classYear());
        String major = cleanOptional(request.major());

        StudentProfile profile = repository
                .findByClerkUserId(clerkUserId)
                .orElseGet(() -> new StudentProfile(clerkUserId, displayName));

        profile.update(displayName, school, classYear, major);

        StudentProfile saved = repository.save(profile);

        return toResponse(clerkUserId, saved);
    }

    private StudentProfileResponse toResponse(
            String clerkUserId,
            StudentProfile profile) {
        return new StudentProfileResponse(
                clerkUserId,
                profile.getDisplayName(),
                profile.getSchool(),
                profile.getClassYear(),
                profile.getMajor());
    }

    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeClassYear(String value) {
        String cleaned = cleanOptional(value);

        return cleaned == null
                ? null
                : cleaned.toUpperCase(Locale.ROOT);
    }
}
