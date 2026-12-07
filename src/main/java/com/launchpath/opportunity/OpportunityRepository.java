package com.launchpath.opportunity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {

    // Filter by individual fields
    Page<Opportunity> findByOpportunityType(
            OpportunityType opportunityType,
            Pageable pageable
    );

    Page<Opportunity> findByWorkMode(
            WorkMode workMode,
            Pageable pageable
    );

    Page<Opportunity> findByAvailabilityStatus(
            AvailabilityStatus availabilityStatus,
            Pageable pageable
    );

    // Filter by combinations of two fields
    Page<Opportunity> findByOpportunityTypeAndWorkMode(
            OpportunityType opportunityType,
            WorkMode workMode,
            Pageable pageable
    );

    Page<Opportunity> findByOpportunityTypeAndAvailabilityStatus(
            OpportunityType opportunityType,
            AvailabilityStatus availabilityStatus,
            Pageable pageable
    );

    Page<Opportunity> findByWorkModeAndAvailabilityStatus(
            WorkMode workMode,
            AvailabilityStatus availabilityStatus,
            Pageable pageable
    );

    // Filter by all three fields
    Page<Opportunity> findByOpportunityTypeAndWorkModeAndAvailabilityStatus(
            OpportunityType opportunityType,
            WorkMode workMode,
            AvailabilityStatus availabilityStatus,
            Pageable pageable
    );

    // Find opportunities belonging to an organization
    List<Opportunity> findByOrganization_Id(UUID organizationId);
}
