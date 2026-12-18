package com.launchpath.audit;

import com.launchpath.opportunity.ReviewStatus;

import java.time.Instant;
import java.util.UUID;

public record ModerationAuditResponse(
        UUID id,
        UUID opportunityId,
        String opportunityTitle,
        ReviewStatus previousStatus,
        ReviewStatus newStatus,
        String reviewedBy,
        Instant reviewedAt
) {

    public static ModerationAuditResponse from(ModerationAudit audit) {
        return new ModerationAuditResponse(
                audit.getId(),
                audit.getOpportunityId(),
                audit.getOpportunityTitle(),
                audit.getPreviousStatus(),
                audit.getNewStatus(),
                audit.getReviewedBy(),
                audit.getReviewedAt()
        );
    }
}
