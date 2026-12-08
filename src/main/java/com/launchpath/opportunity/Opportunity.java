package com.launchpath.opportunity;

import com.launchpath.organization.Organization;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "opportunities")
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 5000)
    private String description;

    @Column(length = 100)
    private String field;

    @Enumerated(EnumType.STRING)
    @Column(name = "opportunity_type", nullable = false)
    private OpportunityType opportunityType;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false)
    private WorkMode workMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.UNKNOWN;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    // Temporary legacy field. We will remove it after migrating existing data.
    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    // New relationship: many opportunities can belong to one organization.
    // Nullable for now so existing database rows remain valid.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(name = "application_url")
    private String applicationUrl;

    private LocalDate deadline;

    protected Opportunity() {
    }

    @PrePersist
    protected void setDefaultReviewStatus() {
        if (reviewStatus == null) {
            reviewStatus = ReviewStatus.PENDING;
        }
    }

    // Existing constructor retained for compatibility with current code and tests.
    public Opportunity(
            String title,
            String description,
            String field,
            OpportunityType opportunityType,
            WorkMode workMode,
            String organizationName,
            String applicationUrl,
            LocalDate deadline
    ) {
        this.title = title;
        this.description = description;
        this.field = field;
        this.opportunityType = opportunityType;
        this.workMode = workMode;
        this.organizationName = organizationName;
        this.applicationUrl = applicationUrl;
        this.deadline = deadline;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getField() {
        return field;
    }

    public OpportunityType getOpportunityType() {
        return opportunityType;
    }

    public WorkMode getWorkMode() {
        return workMode;
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public String getOrganizationName() {
        if (organization != null) {
            return organization.getName();
        }

        return organizationName;
    }

    public Organization getOrganization() {
        return organization;
    }

    public String getApplicationUrl() {
        return applicationUrl;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;

        if (organization != null) {
            this.organizationName = organization.getName();
        }
    }

    public void approve() {
        this.reviewStatus = ReviewStatus.APPROVED;
    }

    public void reject() {
        this.reviewStatus = ReviewStatus.REJECTED;
    }

    public void updateDetails(
            String title,
            String description,
            String field,
            OpportunityType opportunityType,
            WorkMode workMode,
            String organizationName,
            String applicationUrl,
            LocalDate deadline
    ) {
        this.title = title;
        this.description = description;
        this.field = field;
        this.opportunityType = opportunityType;
        this.workMode = workMode;
        this.organizationName = organizationName;
        this.organization = null;
        this.applicationUrl = applicationUrl;
        this.deadline = deadline;
    }
}
