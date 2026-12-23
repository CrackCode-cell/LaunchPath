package com.launchpath.organization;

import java.util.UUID;

public record OrganizationModerationResponse(
        UUID id,
        String name,
        String website,
        String description,
        OrganizationStatus verificationStatus
) {
    public static OrganizationModerationResponse from(Organization organization) {
        return new OrganizationModerationResponse(
                organization.getId(),
                organization.getName(),
                organization.getWebsite(),
                organization.getDescription(),
                organization.getVerificationStatus()
        );
    }
}
