package com.launchpath.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(

        @NotBlank
        @Size(max = 180)
        String name,

        @Size(max = 500)
        String website,

        @Size(max = 2000)
        String description

) {
}
