package com.launchpath.audit;

import com.launchpath.opportunity.ReviewStatus;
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

    Page<ModerationAudit> findByOpportunityIdAndReviewedByIgnoreCaseOrderByReviewedAtDesc(
            UUID opportunityId,
            String reviewedBy,
            Pageable pageable
    );

    Page<ModerationAudit> findByOpportunityIdAndNewStatusOrderByReviewedAtDesc(
            UUID opportunityId,
            ReviewStatus newStatus,
            Pageable pageable
    );

    Page<ModerationAudit> findByOpportunityIdAndReviewedByIgnoreCaseAndNewStatusOrderByReviewedAtDesc(
            UUID opportunityId,
            String reviewedBy,
            ReviewStatus newStatus,
            Pageable pageable
    );

    Page<ModerationAudit> findAllByOrderByReviewedAtDesc(Pageable pageable);

    Page<ModerationAudit> findByReviewedByIgnoreCaseOrderByReviewedAtDesc(
            String reviewedBy,
            Pageable pageable
    );

    Page<ModerationAudit> findByNewStatusOrderByReviewedAtDesc(
            ReviewStatus newStatus,
            Pageable pageable
    );

    Page<ModerationAudit> findByReviewedByIgnoreCaseAndNewStatusOrderByReviewedAtDesc(
            String reviewedBy,
            ReviewStatus newStatus,
            Pageable pageable
    );

}
