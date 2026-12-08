package com.launchpath.opportunity;

import java.time.LocalDate;
import java.util.UUID;

public record OpportunityResponse(
        UUID id,
        String title,
        String description,
        String field,
        OpportunityType opportunityType,
        WorkMode workMode,
        AvailabilityStatus availabilityStatus,
        ReviewStatus reviewStatus,
        String organizationName,
        String applicationUrl,
        LocalDate deadline
) {

    public static OpportunityResponse from(Opportunity opportunity) {
        return new OpportunityResponse(
                opportunity.getId(),
                opportunity.getTitle(),
                opportunity.getDescription(),
                opportunity.getField(),
                opportunity.getOpportunityType(),
                opportunity.getWorkMode(),
                opportunity.getAvailabilityStatus(),
                opportunity.getReviewStatus(),
                opportunity.getOrganizationName(),
                opportunity.getApplicationUrl(),
                opportunity.getDeadline()
        );
    }
}
