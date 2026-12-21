package com.launchpath.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentProfileRequest(

        @NotBlank
        @Size(max = 100)
        String displayName,

        @Size(max = 180)
        String school,

        @Size(max = 40)
        String classYear,

        @Size(max = 100)
        String major

) {
}
