package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OpportunityService {

    private final OpportunityRepository repository;

    public OpportunityService(OpportunityRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<OpportunityResponse> findAll(
            int page,
            int size,
            OpportunityType opportunityType,
            WorkMode workMode,
            AvailabilityStatus availabilityStatus) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("title").ascending()
        );

        Page<Opportunity> opportunities;

        // All three filters
        if (opportunityType != null
                && workMode != null
                && availabilityStatus != null) {

            opportunities =
                    repository.findByOpportunityTypeAndWorkModeAndAvailabilityStatus(
                            opportunityType,
                            workMode,
                            availabilityStatus,
                            pageable
                    );

        // Two filters
        } else if (opportunityType != null && workMode != null) {

            opportunities = repository.findByOpportunityTypeAndWorkMode(
                    opportunityType,
                    workMode,
                    pageable
            );

        } else if (opportunityType != null
                && availabilityStatus != null) {

            opportunities =
                    repository.findByOpportunityTypeAndAvailabilityStatus(
                            opportunityType,
                            availabilityStatus,
                            pageable
                    );

        } else if (workMode != null && availabilityStatus != null) {

            opportunities = repository.findByWorkModeAndAvailabilityStatus(
                    workMode,
                    availabilityStatus,
                    pageable
            );

        // Individual filters
        } else if (opportunityType != null) {

            opportunities = repository.findByOpportunityType(
                    opportunityType,
                    pageable
            );

        } else if (workMode != null) {

            opportunities = repository.findByWorkMode(
                    workMode,
                    pageable
            );

        } else if (availabilityStatus != null) {

            opportunities = repository.findByAvailabilityStatus(
                    availabilityStatus,
                    pageable
            );

        } else {

            opportunities = repository.findAll(pageable);
        }

        Page<OpportunityResponse> responsePage =
                opportunities.map(OpportunityResponse::from);

        return PageResponse.from(responsePage);
    }

    public OpportunityResponse findById(UUID id) {
        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        return OpportunityResponse.from(opportunity);
    }

    @Transactional
    public OpportunityResponse create(CreateOpportunityRequest request) {
        Opportunity opportunity = new Opportunity(
                request.title(),
                request.description(),
                request.field(),
                request.opportunityType(),
                request.workMode(),
                request.organizationName(),
                request.applicationUrl(),
                request.deadline()
        );

        Opportunity savedOpportunity = repository.save(opportunity);

        return OpportunityResponse.from(savedOpportunity);
    }

    @Transactional
    public OpportunityResponse update(
            UUID id,
            UpdateOpportunityRequest request) {

        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        opportunity.updateDetails(
                request.title(),
                request.description(),
                request.field(),
                request.opportunityType(),
                request.workMode(),
                request.organizationName(),
                request.applicationUrl(),
                request.deadline()
        );

        return OpportunityResponse.from(opportunity);
    }

    @Transactional
    public void delete(UUID id) {
        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        repository.delete(opportunity);
    }
}
