package com.launchpath.opportunity.dto;

import com.launchpath.opportunity.OpportunityType;
import com.launchpath.opportunity.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateOpportunityRequest(
        @NotBlank
        @Size(max = 180)
        String title,

        @Size(max = 5000)
        String description,

        @Size(max = 100)
        String field,

        @NotNull
        OpportunityType opportunityType,

        @NotNull
        WorkMode workMode,

        @NotBlank
        @Size(max = 180)
        String organizationName,

        String applicationUrl,
        LocalDate deadline
) {}
