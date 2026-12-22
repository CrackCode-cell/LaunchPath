package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/admin/opportunities")
public class AdminOpportunityController {

    private final OpportunityService service;

    public AdminOpportunityController(OpportunityService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public AdminOpportunitySummary getSummary() {
        return service.getAdminSummary();
    }

    @GetMapping("/pending")
    public PageResponse<OpportunityResponse> findPending(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(50) int size) {

        return service.findPending(page, size);
    }

    @PatchMapping("/{id}/approve")
    public OpportunityResponse approve(@PathVariable UUID id) {
        return service.approve(id);
    }

    @PatchMapping("/{id}/reject")
    public OpportunityResponse reject(@PathVariable UUID id) {
        return service.reject(id);
    }

    @GetMapping("/history")
    public PageResponse<com.launchpath.audit.ModerationAuditResponse> findAllHistory(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String reviewedBy,
            @RequestParam(required = false) ReviewStatus decision) {

        return service.findAllModerationHistory(
                page, size, reviewedBy, decision
        );
    }

    @GetMapping("/{id}/history")
    public PageResponse<com.launchpath.audit.ModerationAuditResponse> findHistory(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String reviewedBy,
            @RequestParam(required = false) ReviewStatus decision) {

        return service.findModerationHistory(
                id, page, size, reviewedBy, decision
        );
    }
}
