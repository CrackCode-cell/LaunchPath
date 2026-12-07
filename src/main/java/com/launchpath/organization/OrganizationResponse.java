package com.launchpath.organization;

import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        String website,
        String description
) {

    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getWebsite(),
                organization.getDescription()
        );
    }
}
