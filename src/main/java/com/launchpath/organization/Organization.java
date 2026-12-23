package com.launchpath.organization;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(length = 500)
    private String website;

    @Column(length = 2000)
    private String description;

    @Column(name = "owner_clerk_user_id", unique = true, length = 255)
    private String ownerClerkUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20,
            columnDefinition = "varchar(20) default 'PENDING'")
    private OrganizationStatus verificationStatus = OrganizationStatus.PENDING;



    protected Organization() {
    }

    public Organization(String name, String website, String description) {
        this.name = name;
        this.website = website;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getWebsite() {
        return website;
    }

    public String getDescription() {
        return description;
    }

    public String getOwnerClerkUserId() {
        return ownerClerkUserId;
    }

    public OrganizationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void approve() {
        this.verificationStatus = OrganizationStatus.APPROVED;
    }

    public void reject() {
        this.verificationStatus = OrganizationStatus.REJECTED;
    }


    public void assignOwner(String clerkUserId) {
        if (clerkUserId == null || clerkUserId.isBlank()) {
            throw new IllegalArgumentException("A valid Clerk user ID is required.");
        }
        this.ownerClerkUserId = clerkUserId;
    }

}
