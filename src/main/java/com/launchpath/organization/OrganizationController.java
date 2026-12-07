package com.launchpath.organization;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.OpportunityResponse;
import com.launchpath.opportunity.OpportunityService;
import com.launchpath.organization.dto.CreateOrganizationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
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
    public PageResponse<OrganizationResponse> findAll(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,
            @RequestParam(defaultValue = "10")
            @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "name")
            @Pattern(regexp = "name") String sortBy,
            @RequestParam(defaultValue = "asc")
            @Pattern(regexp = "(?i)(asc|desc)") String direction) {

        if ("name".equals(sortBy) && "asc".equalsIgnoreCase(direction)) {
            return service.findAll(page, size);
        }

        return service.findAll(page, size, sortBy, direction);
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
