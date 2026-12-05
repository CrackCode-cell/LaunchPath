package com.launchpath.opportunity;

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

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    @Column(name = "application_url")
    private String applicationUrl;

    private LocalDate deadline;

    protected Opportunity() {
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

    public String getOrganizationName() {
        return organizationName;
    }

    public String getApplicationUrl() {
        return applicationUrl;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void updateDetails(
            String title,
            String description,
            String field,
            OpportunityType opportunityType,
            WorkMode workMode,
            String organizationName,
            String applicationUrl,
            LocalDate deadline) {

        this.title = title;
        this.description = description;
        this.field = field;
        this.opportunityType = opportunityType;
        this.workMode = workMode;
        this.organizationName = organizationName;
        this.applicationUrl = applicationUrl;
        this.deadline = deadline;
    }

}
