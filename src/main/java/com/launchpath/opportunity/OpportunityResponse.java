package com.launchpath.opportunity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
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
    LocalDate deadline,
    Set<String> eligibleClassYears,
    Set<String> eligibleMajors,
    BigDecimal minimumGpa,
    EligibilityStatus eligibilityStatus,
    LocalDate lastVerifiedDate,
    String sourceUrl
) {
    public OpportunityResponse(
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
        this(
            id, title, description, field, opportunityType, workMode,
            availabilityStatus, reviewStatus, organizationName,
            applicationUrl, deadline, Set.of(), Set.of(), null,
            EligibilityStatus.UNKNOWN, null, null
        );
    }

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
            opportunity.getDeadline(),
            opportunity.getEligibleClassYears(),
            opportunity.getEligibleMajors(),
            opportunity.getMinimumGpa(),
            opportunity.getEligibilityStatus(),
            opportunity.getLastVerifiedDate(),
            opportunity.getSourceUrl()
        );
    }
}
