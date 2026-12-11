package com.launchpath.opportunity.dto;

import com.launchpath.opportunity.EligibilityStatus;
import com.launchpath.opportunity.OpportunityType;
import com.launchpath.opportunity.WorkMode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record UpdateOpportunityRequest(
    @NotBlank @Size(max = 180) String title,
    @Size(max = 5000) String description,
    @Size(max = 100) String field,
    @NotNull OpportunityType opportunityType,
    @NotNull WorkMode workMode,
    @NotNull UUID organizationId,
    @Pattern(regexp = "https?://.+", message = "Application URL must use HTTP or HTTPS")
    String applicationUrl,
    LocalDate deadline,
    Set<String> eligibleClassYears,
    Set<String> eligibleMajors,
    @DecimalMin("0.00") @DecimalMax("4.00") BigDecimal minimumGpa,
    EligibilityStatus eligibilityStatus,
    LocalDate lastVerifiedDate,
    @Pattern(regexp = "https?://.+", message = "Source URL must use HTTP or HTTPS")
    String sourceUrl
) {
    public UpdateOpportunityRequest(
        String title,
        String description,
        String field,
        OpportunityType opportunityType,
        WorkMode workMode,
        UUID organizationId,
        String applicationUrl,
        LocalDate deadline
    ) {
        this(
            title, description, field, opportunityType, workMode,
            organizationId, applicationUrl, deadline,
            Set.of(), Set.of(), null, EligibilityStatus.UNKNOWN, null, null
        );
    }
}
