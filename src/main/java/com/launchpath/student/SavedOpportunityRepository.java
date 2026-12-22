package com.launchpath.student;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedOpportunityRepository
        extends JpaRepository<SavedOpportunity, UUID> {

    List<SavedOpportunity> findAllByClerkUserIdOrderBySavedAtDesc(
        String clerkUserId
    );

    boolean existsByClerkUserIdAndOpportunity_Id(
        String clerkUserId,
        UUID opportunityId
    );

    void deleteByClerkUserIdAndOpportunity_Id(
        String clerkUserId,
        UUID opportunityId
    );
}
