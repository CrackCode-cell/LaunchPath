package com.launchpath.opportunity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {

    @Query("""
            SELECT o FROM Opportunity o
            WHERE o.reviewStatus = :reviewStatus
            AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
            AND (:workMode IS NULL OR o.workMode = :workMode)
            AND (:availabilityStatus IS NULL OR o.availabilityStatus = :availabilityStatus)
            """)
    Page<Opportunity> findByFiltersAndReviewStatus(
            @Param("reviewStatus") ReviewStatus reviewStatus,
            @Param("opportunityType") OpportunityType opportunityType,
            @Param("workMode") WorkMode workMode,
            @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
            Pageable pageable
    );

    Optional<Opportunity> findByIdAndReviewStatus(
            UUID id,
            ReviewStatus reviewStatus
    );

    List<Opportunity> findByOrganization_IdAndReviewStatus(
            UUID organizationId,
            ReviewStatus reviewStatus
    );

    // Administrative review queries

    Page<Opportunity> findByReviewStatus(
            ReviewStatus reviewStatus,
            Pageable pageable
    );
}
