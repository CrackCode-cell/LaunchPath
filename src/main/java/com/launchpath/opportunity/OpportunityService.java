package com.launchpath.opportunity;

import com.launchpath.audit.ModerationAudit;

import com.launchpath.audit.ModerationAuditResponse;

import com.launchpath.audit.ModerationAuditRepository;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationNotFoundException;
import com.launchpath.organization.OrganizationRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class OpportunityService {

    private final OpportunityRepository repository;
    private final OrganizationRepository organizationRepository;
    private final ModerationAuditRepository auditRepository;

    public OpportunityService(
        OpportunityRepository repository,
        OrganizationRepository organizationRepository,
            ModerationAuditRepository auditRepository
    ) {
        this.repository = repository;
        this.organizationRepository = organizationRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
        int page,
        int size,
        OpportunityType opportunityType,
        WorkMode workMode,
        AvailabilityStatus availabilityStatus
    ) {
        return findAll(
            page, size, opportunityType, workMode,
            availabilityStatus, null, "title", "asc"
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
        int page,
        int size,
        OpportunityType opportunityType,
        WorkMode workMode,
        AvailabilityStatus availabilityStatus,
        String sortBy,
        String direction
    ) {
        return findAll(
            page, size, opportunityType, workMode,
            availabilityStatus, null, sortBy, direction
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
        int page,
        int size,
        OpportunityType opportunityType,
        WorkMode workMode,
        AvailabilityStatus availabilityStatus,
        String search,
        String sortBy,
        String direction
    ) {
        return findAll(
            page, size, opportunityType, workMode,
            availabilityStatus, search, null, null, sortBy, direction
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
        int page,
        int size,
        OpportunityType opportunityType,
        WorkMode workMode,
        AvailabilityStatus availabilityStatus,
        String search,
        String classYear,
        String major,
        String sortBy,
        String direction
    ) {
        if (!List.of("title", "deadline").contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be title or deadline");
        }

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(sortDirection, sortBy)
        );

        String normalizedSearch =
            search == null || search.isBlank() ? null : search.trim();

        String normalizedClassYear =
            classYear == null || classYear.isBlank() ? null : classYear.trim();

        String normalizedMajor =
            major == null || major.isBlank()
                ? null
                : major.trim().toLowerCase(Locale.ROOT);

        Page<Opportunity> opportunities;

        if (normalizedClassYear != null && normalizedMajor != null) {

            opportunities = repository.findByEligibilityFilters(
                ReviewStatus.APPROVED,
                opportunityType,
                workMode,
                availabilityStatus,
                normalizedSearch,
                normalizedClassYear,
                normalizedMajor,
                pageable
            );

        } else if (normalizedClassYear != null) {

            opportunities = repository.findByClassYearFilter(
                ReviewStatus.APPROVED,
                opportunityType,
                workMode,
                availabilityStatus,
                normalizedSearch,
                normalizedClassYear,
                pageable
            );

        } else if (normalizedMajor != null) {

            opportunities = repository.findByMajorFilter(
                ReviewStatus.APPROVED,
                opportunityType,
                workMode,
                availabilityStatus,
                normalizedSearch,
                normalizedMajor,
                pageable
            );

        } else if (normalizedSearch == null) {

            opportunities = repository.findByFiltersAndReviewStatus(
                ReviewStatus.APPROVED,
                opportunityType,
                workMode,
                availabilityStatus,
                pageable
            );

        } else {

            opportunities = repository.findByFiltersAndSearchAndReviewStatus(
                ReviewStatus.APPROVED,
                opportunityType,
                workMode,
                availabilityStatus,
                normalizedSearch,
                pageable
            );
        }

        return PageResponse.from(
            opportunities.map(OpportunityResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public AdminOpportunitySummary getAdminSummary() {
        return new AdminOpportunitySummary(
                repository.countByReviewStatus(ReviewStatus.PENDING),
                repository.countByReviewStatus(ReviewStatus.APPROVED),
                repository.countByReviewStatus(ReviewStatus.REJECTED)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findPending(int page, int size) {
        Pageable pageable = PageRequest.of(
            page, size, Sort.by(Sort.Direction.DESC, "id")
        );

        Page<OpportunityResponse> responsePage =
            repository.findByReviewStatus(ReviewStatus.PENDING, pageable)
                .map(OpportunityResponse::from);

        return PageResponse.from(responsePage);
    }

    @Transactional
    public OpportunityResponse approve(UUID id) {
        return reviewOpportunity(id, ReviewStatus.APPROVED);
    }

    @Transactional
    public OpportunityResponse reject(UUID id) {
        return reviewOpportunity(id, ReviewStatus.REJECTED);
    }

    private OpportunityResponse reviewOpportunity(
            UUID id,
            ReviewStatus newStatus
    ) {
        Opportunity opportunity = findPendingOpportunity(id);

        ReviewStatus previousStatus = opportunity.getReviewStatus();

        var authentication =
                org.springframework.security.core.context.SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String reviewedBy = authentication != null && authentication.isAuthenticated()
                ? authentication.getName()
                : "system";

        ModerationAudit audit = new ModerationAudit(
                opportunity.getId(),
                opportunity.getTitle(),
                previousStatus,
                newStatus,
                reviewedBy,
                java.time.Instant.now()
        );

        if (newStatus == ReviewStatus.APPROVED) {
            opportunity.approve();
        } else {
            opportunity.reject();
        }

        auditRepository.save(audit);

        return OpportunityResponse.from(opportunity);
    }

    private Opportunity findPendingOpportunity(UUID id) {
        return repository.findByIdAndReviewStatus(id, ReviewStatus.PENDING)
            .orElseThrow(() -> new IllegalStateException(
                "Opportunity " + id + " does not exist or is not pending review"
            ));
    }

    @Transactional(readOnly = true)
    public OpportunityResponse findById(UUID id) {
        Opportunity opportunity = repository.findByIdAndReviewStatus(
            id, ReviewStatus.APPROVED
        ).orElseThrow(() -> new OpportunityNotFoundException(id));

        return OpportunityResponse.from(opportunity);
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findByOrganizationId(UUID organizationId) {
        organizationRepository.findById(organizationId)
            .orElseThrow(() -> new OrganizationNotFoundException(organizationId));

        return repository.findByOrganization_IdAndReviewStatus(
            organizationId, ReviewStatus.APPROVED
        ).stream().map(OpportunityResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findOwnedOpportunities(UUID organizationId) {
        return repository.findByOrganization_Id(organizationId)
                .stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    @Transactional
    public OpportunityResponse createForOrganization(
            UUID organizationId,
            String clerkUserId,
            CreateOpportunityRequest request) {

        if (!organizationId.equals(request.organizationId())) {
            throw new IllegalArgumentException(
                    "The organization ID in the URL must match the request body."
            );
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException(organizationId));

        if (organization.getOwnerClerkUserId() == null
                || !organization.getOwnerClerkUserId().equals(clerkUserId)) {
            throw new AccessDeniedException(
                    "You do not have permission to submit opportunities for this organization."
            );
        }

        return create(request);
    }

    @Transactional
    public OpportunityResponse create(CreateOpportunityRequest request) {
        Organization organization = organizationRepository.findById(
            request.organizationId()
        ).orElseThrow(() ->
            new OrganizationNotFoundException(request.organizationId())
        );

        Opportunity opportunity = new Opportunity(
            request.title(),
            request.description(),
            request.field(),
            request.opportunityType(),
            request.workMode(),
            organization.getName(),
            request.applicationUrl(),
            request.deadline()
        );

        opportunity.setOrganization(organization);

        opportunity.updateEligibility(
            request.eligibleClassYears(),
            request.eligibleMajors(),
            request.minimumGpa(),
            request.eligibilityStatus(),
            request.lastVerifiedDate(),
            request.sourceUrl()
        );

        return OpportunityResponse.from(repository.save(opportunity));
    }

    @Transactional
    public OpportunityResponse update(UUID id, UpdateOpportunityRequest request) {
        Opportunity opportunity = repository.findById(id)
            .orElseThrow(() -> new OpportunityNotFoundException(id));

        Organization organization = organizationRepository.findById(
            request.organizationId()
        ).orElseThrow(() ->
            new OrganizationNotFoundException(request.organizationId())
        );

        opportunity.updateDetails(
            request.title(),
            request.description(),
            request.field(),
            request.opportunityType(),
            request.workMode(),
            organization.getName(),
            request.applicationUrl(),
            request.deadline()
        );

        opportunity.setOrganization(organization);

        opportunity.updateEligibility(
            request.eligibleClassYears(),
            request.eligibleMajors(),
            request.minimumGpa(),
            request.eligibilityStatus(),
            request.lastVerifiedDate(),
            request.sourceUrl()
        );

        return OpportunityResponse.from(opportunity);
    }

    @Transactional
    public void delete(UUID id) {
        Opportunity opportunity = repository.findById(id)
            .orElseThrow(() -> new OpportunityNotFoundException(id));

        repository.delete(opportunity);
    }

    @Transactional(readOnly = true)
    public PageResponse<ModerationAuditResponse> findModerationHistory(
            UUID id,
            int page,
            int size,
            String reviewedBy,
            ReviewStatus decision
    ) {
        var pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "reviewedAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        String normalizedReviewer =
                reviewedBy == null || reviewedBy.isBlank()
                        ? null
                        : reviewedBy.trim();

        Page<ModerationAudit> audits;

        if (normalizedReviewer != null && decision != null) {
            audits = auditRepository
                    .findByOpportunityIdAndReviewedByIgnoreCaseAndNewStatusOrderByReviewedAtDesc(
                            id, normalizedReviewer, decision, pageable
                    );
        } else if (normalizedReviewer != null) {
            audits = auditRepository
                    .findByOpportunityIdAndReviewedByIgnoreCaseOrderByReviewedAtDesc(
                            id, normalizedReviewer, pageable
                    );
        } else if (decision != null) {
            audits = auditRepository
                    .findByOpportunityIdAndNewStatusOrderByReviewedAtDesc(
                            id, decision, pageable
                    );
        } else {
            audits = auditRepository
                    .findByOpportunityIdOrderByReviewedAtDesc(id, pageable);
        }

        return PageResponse.from(
                audits.map(ModerationAuditResponse::from)
        );
    }


    @Transactional(readOnly = true)
    public PageResponse<ModerationAuditResponse> findAllModerationHistory(
            int page,
            int size,
            String reviewedBy,
            ReviewStatus decision
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "reviewedAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        String normalizedReviewer =
                reviewedBy == null || reviewedBy.isBlank()
                        ? null
                        : reviewedBy.trim();

        Page<ModerationAudit> audits;

        if (normalizedReviewer != null && decision != null) {
            audits = auditRepository
                    .findByReviewedByIgnoreCaseAndNewStatusOrderByReviewedAtDesc(
                            normalizedReviewer, decision, pageable
                    );
        } else if (normalizedReviewer != null) {
            audits = auditRepository
                    .findByReviewedByIgnoreCaseOrderByReviewedAtDesc(
                            normalizedReviewer, pageable
                    );
        } else if (decision != null) {
            audits = auditRepository
                    .findByNewStatusOrderByReviewedAtDesc(decision, pageable);
        } else {
            audits = auditRepository
                    .findAllByOrderByReviewedAtDesc(pageable);
        }

        return PageResponse.from(
                audits.map(ModerationAuditResponse::from)
        );
    }

}