package com.launchpath.audit;

import com.launchpath.opportunity.ReviewStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "moderation_audits")
public class ModerationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID opportunityId;

    @Column(nullable = false, length = 180)
    private String opportunityTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewStatus newStatus;

    @Column(nullable = false, length = 100)
    private String reviewedBy;

    @Column(nullable = false)
    private Instant reviewedAt;

    protected ModerationAudit() {
    }

    public ModerationAudit(
            UUID opportunityId,
            String opportunityTitle,
            ReviewStatus previousStatus,
            ReviewStatus newStatus,
            String reviewedBy,
            Instant reviewedAt) {

        this.opportunityId = opportunityId;
        this.opportunityTitle = opportunityTitle;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOpportunityId() {
        return opportunityId;
    }

    public String getOpportunityTitle() {
        return opportunityTitle;
    }

    public ReviewStatus getPreviousStatus() {
        return previousStatus;
    }

    public ReviewStatus getNewStatus() {
        return newStatus;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}
