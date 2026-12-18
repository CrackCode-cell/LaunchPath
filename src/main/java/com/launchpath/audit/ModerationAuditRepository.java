package com.launchpath.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ModerationAuditRepository
        extends JpaRepository<ModerationAudit, UUID> {

    List<ModerationAudit> findByOpportunityIdOrderByReviewedAtDesc(
            UUID opportunityId
    );
}
