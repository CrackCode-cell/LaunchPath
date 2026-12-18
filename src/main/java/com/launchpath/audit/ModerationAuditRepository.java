package com.launchpath.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ModerationAuditRepository
        extends JpaRepository<ModerationAudit, UUID> {

    Page<ModerationAudit> findByOpportunityIdOrderByReviewedAtDesc(
            UUID opportunityId,
            Pageable pageable
    );
}
