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
                page,
                size,
                opportunityType,
                workMode,
                availabilityStatus,
                "title",
                "asc"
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

        if (!List.of("title", "deadline").contains(sortBy)) {
            throw new IllegalArgumentException(
                    "sortBy must be title or deadline"
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Opportunity> opportunities;

        if (opportunityType != null
                && workMode != null
                && availabilityStatus != null) {
            opportunities =
                    repository.findByOpportunityTypeAndWorkModeAndAvailabilityStatus(
                            opportunityType, workMode, availabilityStatus, pageable
                    );
        } else if (opportunityType != null && workMode != null) {
            opportunities = repository.findByOpportunityTypeAndWorkMode(
                    opportunityType, workMode, pageable
            );
        } else if (opportunityType != null && availabilityStatus != null) {
            opportunities =
                    repository.findByOpportunityTypeAndAvailabilityStatus(
                            opportunityType, availabilityStatus, pageable
                    );
        } else if (workMode != null && availabilityStatus != null) {
            opportunities = repository.findByWorkModeAndAvailabilityStatus(
                    workMode, availabilityStatus, pageable
            );
        } else if (opportunityType != null) {
            opportunities = repository.findByOpportunityType(
                    opportunityType, pageable
            );
        } else if (workMode != null) {
            opportunities = repository.findByWorkMode(
                    workMode, pageable
            );
        } else if (availabilityStatus != null) {
            opportunities = repository.findByAvailabilityStatus(
                    availabilityStatus, pageable
            );
        } else {
            opportunities = repository.findAll(pageable);
        }

        Page<OpportunityResponse> responsePage =
                opportunities.map(OpportunityResponse::from);

        return PageResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public OpportunityResponse findById(UUID id) {
        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        return OpportunityResponse.from(opportunity);
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findByOrganizationId(UUID organizationId) {
        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(organizationId)
                );

        return repository.findByOrganization_Id(organizationId)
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
