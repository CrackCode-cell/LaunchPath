package com.launchpath.student.dto;

public record StudentProfileResponse(
        String userId,
        String displayName,
        String school,
        String classYear,
        String major
) {
}
