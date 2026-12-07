package com.launchpath.organization;

import com.launchpath.opportunity.OpportunityResponse;
import com.launchpath.opportunity.OpportunityService;
import com.launchpath.organization.dto.CreateOrganizationRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationService service;
    private final OpportunityService opportunityService;

    public OrganizationController(
            OrganizationService service,
            OpportunityService opportunityService) {

        this.service = service;
        this.opportunityService = opportunityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse create(
            @Valid @RequestBody CreateOrganizationRequest request) {

        return service.create(request);
    }

    @GetMapping
    public List<OrganizationResponse> findAll() {

        return service.findAll();
    }

    @GetMapping("/{id}")
    public OrganizationResponse findById(@PathVariable UUID id) {

        return service.findById(id);
    }

    @GetMapping("/{organizationId}/opportunities")
    public List<OpportunityResponse> findOpportunities(
            @PathVariable UUID organizationId) {

        return opportunityService.findByOrganizationId(organizationId);
    }
}
