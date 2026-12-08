package com.launchpath.opportunity;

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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OpportunityService {

    private final OpportunityRepository repository;
    private final OrganizationRepository organizationRepository;

    public OpportunityService(
            OpportunityRepository repository,
            OrganizationRepository organizationRepository) {
        this.repository = repository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
            int page,
            int size,
            OpportunityType opportunityType,
            WorkMode workMode,
            AvailabilityStatus availabilityStatus) {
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
            String direction) {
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
            String direction) {

        if (!List.of("title", "deadline").contains(sortBy)) {
            throw new IllegalArgumentException(
                    "sortBy must be title or deadline"
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy)
        );

        String normalizedSearch =
                search == null || search.isBlank()
                        ? null
                        : search.trim();

        Page<Opportunity> opportunities;

        if (normalizedSearch == null) {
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

        Page<OpportunityResponse> responsePage =
                opportunities.map(OpportunityResponse::from);

        return PageResponse.from(responsePage);
    }

    // Administrative review: retrieve opportunities awaiting review.

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findPending(
            int page,
            int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "id")
        );

        Page<OpportunityResponse> responsePage =
                repository.findByReviewStatus(
                        ReviewStatus.PENDING,
                        pageable
                ).map(OpportunityResponse::from);

        return PageResponse.from(responsePage);
    }

    // Administrative review: approve a pending opportunity.

    @Transactional
    public OpportunityResponse approve(UUID id) {
        Opportunity opportunity = findPendingOpportunity(id);
        opportunity.approve();
        return OpportunityResponse.from(opportunity);
    }

    // Administrative review: reject a pending opportunity.

    @Transactional
    public OpportunityResponse reject(UUID id) {
        Opportunity opportunity = findPendingOpportunity(id);
        opportunity.reject();
        return OpportunityResponse.from(opportunity);
    }

    private Opportunity findPendingOpportunity(UUID id) {
        return repository.findByIdAndReviewStatus(
                id,
                ReviewStatus.PENDING
        ).orElseThrow(() -> new IllegalStateException(
                "Opportunity " + id + " does not exist or is not pending review"
        ));
    }

    @Transactional(readOnly = true)
    public OpportunityResponse findById(UUID id) {
        Opportunity opportunity = repository.findByIdAndReviewStatus(
                id,
                ReviewStatus.APPROVED
        ).orElseThrow(() -> new OpportunityNotFoundException(id));

        return OpportunityResponse.from(opportunity);
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findByOrganizationId(
            UUID organizationId) {

        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(organizationId)
                );

        return repository.findByOrganization_IdAndReviewStatus(
                        organizationId,
                        ReviewStatus.APPROVED
                )
                .stream()
                .map(OpportunityResponse::from)
                .toList();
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

        Opportunity savedOpportunity = repository.save(opportunity);

        return OpportunityResponse.from(savedOpportunity);
    }

    @Transactional
    public OpportunityResponse update(
            UUID id,
            UpdateOpportunityRequest request) {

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

        return OpportunityResponse.from(opportunity);
    }

    @Transactional
    public void delete(UUID id) {
        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        repository.delete(opportunity);
    }
}
