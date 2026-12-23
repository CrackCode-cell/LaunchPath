package com.launchpath.organization;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/organizations")
public class OrganizationModerationController {

    private final OrganizationService organizationService;

    public OrganizationModerationController(
            OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/pending")
    public List<OrganizationModerationResponse> pending() {
        return organizationService.findPendingOrganizations();
    }

    @PatchMapping("/{id}/approve")
    public OrganizationModerationResponse approve(@PathVariable UUID id) {
        return organizationService.approveOrganization(id);
    }

    @PatchMapping("/{id}/reject")
    public OrganizationModerationResponse reject(@PathVariable UUID id) {
        return organizationService.rejectOrganization(id);
    }
}
