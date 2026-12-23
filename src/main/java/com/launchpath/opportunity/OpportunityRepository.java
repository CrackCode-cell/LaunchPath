package com.launchpath.opportunity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {

    @Query("""
        SELECT o FROM Opportunity o
        WHERE o.reviewStatus = :reviewStatus
        AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
        AND (:workMode IS NULL OR o.workMode = :workMode)
        AND (
            :availabilityStatus IS NOT NULL
            OR (
                o.availabilityStatus NOT IN (
                    com.launchpath.opportunity.AvailabilityStatus.CLOSED,
                    com.launchpath.opportunity.AvailabilityStatus.EXPIRED
                )
                AND (o.deadline IS NULL OR o.deadline >= CURRENT_DATE)
            )
        )
        """)
    Page<Opportunity> findByFiltersAndReviewStatus(
        @Param("reviewStatus") ReviewStatus reviewStatus,
        @Param("opportunityType") OpportunityType opportunityType,
        @Param("workMode") WorkMode workMode,
        @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
        Pageable pageable
    );

    Optional<Opportunity> findByIdAndReviewStatus(UUID id, ReviewStatus reviewStatus);

    List<Opportunity> findByOrganization_Id(UUID organizationId);

    List<Opportunity> findByOrganization_IdAndReviewStatus(
        UUID organizationId,
        ReviewStatus reviewStatus
    );

    Page<Opportunity> findByReviewStatus(ReviewStatus reviewStatus, Pageable pageable);

    @Query("""
        SELECT o FROM Opportunity o
        WHERE o.reviewStatus = :reviewStatus
        AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
        AND (:workMode IS NULL OR o.workMode = :workMode)
        AND (
            :availabilityStatus IS NOT NULL
            OR (
                o.availabilityStatus NOT IN (
                    com.launchpath.opportunity.AvailabilityStatus.CLOSED,
                    com.launchpath.opportunity.AvailabilityStatus.EXPIRED
                )
                AND (o.deadline IS NULL OR o.deadline >= CURRENT_DATE)
            )
        )
        AND (
            :search IS NULL OR :search = ''
            OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.organizationName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<Opportunity> findByFiltersAndSearchAndReviewStatus(
        @Param("reviewStatus") ReviewStatus reviewStatus,
        @Param("opportunityType") OpportunityType opportunityType,
        @Param("workMode") WorkMode workMode,
        @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
        @Param("search") String search,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT o FROM Opportunity o
        LEFT JOIN o.eligibleClassYears cy
        WHERE o.reviewStatus = :reviewStatus
        AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
        AND (:workMode IS NULL OR o.workMode = :workMode)
        AND (
            :availabilityStatus IS NOT NULL
            OR (
                o.availabilityStatus NOT IN (
                    com.launchpath.opportunity.AvailabilityStatus.CLOSED,
                    com.launchpath.opportunity.AvailabilityStatus.EXPIRED
                )
                AND (o.deadline IS NULL OR o.deadline >= CURRENT_DATE)
            )
        )
        AND (
            :search IS NULL OR :search = ''
            OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.organizationName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND cy = :classYear
        """)
    Page<Opportunity> findByClassYearFilter(
        @Param("reviewStatus") ReviewStatus reviewStatus,
        @Param("opportunityType") OpportunityType opportunityType,
        @Param("workMode") WorkMode workMode,
        @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
        @Param("search") String search,
        @Param("classYear") String classYear,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT o FROM Opportunity o
        LEFT JOIN o.eligibleMajors m
        WHERE o.reviewStatus = :reviewStatus
        AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
        AND (:workMode IS NULL OR o.workMode = :workMode)
        AND (
            :availabilityStatus IS NOT NULL
            OR (
                o.availabilityStatus NOT IN (
                    com.launchpath.opportunity.AvailabilityStatus.CLOSED,
                    com.launchpath.opportunity.AvailabilityStatus.EXPIRED
                )
                AND (o.deadline IS NULL OR o.deadline >= CURRENT_DATE)
            )
        )
        AND (
            :search IS NULL OR :search = ''
            OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.organizationName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND LOWER(m) = :major
        """)
    Page<Opportunity> findByMajorFilter(
        @Param("reviewStatus") ReviewStatus reviewStatus,
        @Param("opportunityType") OpportunityType opportunityType,
        @Param("workMode") WorkMode workMode,
        @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
        @Param("search") String search,
        @Param("major") String major,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT o FROM Opportunity o
        LEFT JOIN o.eligibleClassYears cy
        LEFT JOIN o.eligibleMajors m
        WHERE o.reviewStatus = :reviewStatus
        AND (:opportunityType IS NULL OR o.opportunityType = :opportunityType)
        AND (:workMode IS NULL OR o.workMode = :workMode)
        AND (
            :availabilityStatus IS NOT NULL
            OR (
                o.availabilityStatus NOT IN (
                    com.launchpath.opportunity.AvailabilityStatus.CLOSED,
                    com.launchpath.opportunity.AvailabilityStatus.EXPIRED
                )
                AND (o.deadline IS NULL OR o.deadline >= CURRENT_DATE)
            )
        )
        AND (
            :search IS NULL OR :search = ''
            OR LOWER(o.title) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(COALESCE(o.organizationName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND cy = :classYear
        AND LOWER(m) = :major
        """)
    Page<Opportunity> findByEligibilityFilters(
        @Param("reviewStatus") ReviewStatus reviewStatus,
        @Param("opportunityType") OpportunityType opportunityType,
        @Param("workMode") WorkMode workMode,
        @Param("availabilityStatus") AvailabilityStatus availabilityStatus,
        @Param("search") String search,
        @Param("classYear") String classYear,
        @Param("major") String major,
        Pageable pageable
    );
    List<Opportunity> findByDeadlineBeforeAndAvailabilityStatusIn(
            LocalDate deadline,
            List<AvailabilityStatus> availabilityStatuses
    );

    long countByReviewStatus(ReviewStatus reviewStatus);
}
