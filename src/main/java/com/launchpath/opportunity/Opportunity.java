package com.launchpath.opportunity;

import com.launchpath.organization.Organization;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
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

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(name = "application_url", length = 1000)
    private String applicationUrl;

    private LocalDate deadline;

    @ElementCollection
    @CollectionTable(
        name = "opportunity_eligible_class_years",
        joinColumns = @JoinColumn(name = "opportunity_id")
    )
    @Column(name = "class_year", length = 30)
    private Set<String> eligibleClassYears = new HashSet<>();

    @ElementCollection
    @CollectionTable(
        name = "opportunity_eligible_majors",
        joinColumns = @JoinColumn(name = "opportunity_id")
    )
    @Column(name = "major", length = 100)
    private Set<String> eligibleMajors = new HashSet<>();

    @Column(name = "minimum_gpa", precision = 3, scale = 2)
    private BigDecimal minimumGpa;

    @Enumerated(EnumType.STRING)
    @Column(name = "eligibility_status", nullable = false)
    private EligibilityStatus eligibilityStatus = EligibilityStatus.UNKNOWN;

    @Column(name = "last_verified_date")
    private LocalDate lastVerifiedDate;

    @Column(name = "source_url", length = 1000)
    private String sourceUrl;

    protected Opportunity() {
    }

    @PrePersist
    protected void setDefaults() {
        if (reviewStatus == null) {
            reviewStatus = ReviewStatus.PENDING;
        }

        if (availabilityStatus == null) {
            availabilityStatus = AvailabilityStatus.UNKNOWN;
        }

        if (eligibilityStatus == null) {
            eligibilityStatus = EligibilityStatus.UNKNOWN;
        }
    }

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

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getField() { return field; }
    public OpportunityType getOpportunityType() { return opportunityType; }
    public WorkMode getWorkMode() { return workMode; }
    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public ReviewStatus getReviewStatus() { return reviewStatus; }

    public String getOrganizationName() {
        return organization != null ? organization.getName() : organizationName;
    }

    public Organization getOrganization() { return organization; }
    public String getApplicationUrl() { return applicationUrl; }
    public LocalDate getDeadline() { return deadline; }

    public Set<String> getEligibleClassYears() {
        return eligibleClassYears == null ? Set.of() : Set.copyOf(eligibleClassYears);
    }

    public Set<String> getEligibleMajors() {
        return eligibleMajors == null ? Set.of() : Set.copyOf(eligibleMajors);
    }

    public BigDecimal getMinimumGpa() { return minimumGpa; }
    public EligibilityStatus getEligibilityStatus() { return eligibilityStatus; }
    public LocalDate getLastVerifiedDate() { return lastVerifiedDate; }
    public String getSourceUrl() { return sourceUrl; }

    public void setOrganization(Organization organization) {
        this.organization = organization;

        if (organization != null) {
            this.organizationName = organization.getName();
        }
    }

    public boolean expireIfPastDeadline(LocalDate today) {
        if (deadline == null || !deadline.isBefore(today)) {
            return false;
        }

        if (availabilityStatus == AvailabilityStatus.CLOSED
                || availabilityStatus == AvailabilityStatus.EXPIRED) {
            return false;
        }

        availabilityStatus = AvailabilityStatus.EXPIRED;
        return true;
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

    public void updateEligibility(
        Set<String> eligibleClassYears,
        Set<String> eligibleMajors,
        BigDecimal minimumGpa,
        EligibilityStatus eligibilityStatus,
        LocalDate lastVerifiedDate,
        String sourceUrl
    ) {
        this.eligibleClassYears = eligibleClassYears == null
            ? new HashSet<>()
            : new HashSet<>(eligibleClassYears);

        this.eligibleMajors = eligibleMajors == null
            ? new HashSet<>()
            : new HashSet<>(eligibleMajors);

        this.minimumGpa = minimumGpa;
        this.eligibilityStatus = eligibilityStatus == null
            ? EligibilityStatus.UNKNOWN
            : eligibilityStatus;
        this.lastVerifiedDate = lastVerifiedDate;
        this.sourceUrl = sourceUrl;
    }
}
