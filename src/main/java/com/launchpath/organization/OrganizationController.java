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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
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

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse registerOwned(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrganizationRequest request) {
        return service.registerOwned(jwt.getSubject(), request);
    }

    @GetMapping("/me/opportunities")
    public List<OpportunityResponse> findMyOpportunities(
            @AuthenticationPrincipal Jwt jwt) {
        OrganizationResponse organization = service.findOwned(jwt.getSubject());
        return opportunityService.findOwnedOpportunities(organization.id());
    }

    @GetMapping("/me")
    public OrganizationResponse findMine(
            @AuthenticationPrincipal Jwt jwt) {
        return service.findOwned(jwt.getSubject());
    }

    @PostMapping("/{organizationId}/opportunities")
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityResponse submitOpportunity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateOpportunityRequest request) {
        return opportunityService.createForOrganization(
                organizationId,
                jwt.getSubject(),
                request
        );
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
