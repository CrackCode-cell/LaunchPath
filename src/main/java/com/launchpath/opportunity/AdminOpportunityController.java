package com.launchpath.opportunity;

import com.launchpath.audit.ModerationAuditResponse;
import com.launchpath.common.PageResponse;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/admin/opportunities")
public class AdminOpportunityController {

    private final OpportunityService service;

    public AdminOpportunityController(OpportunityService service) {
        this.service = service;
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

    @GetMapping("/{id}/history")
    public List<ModerationAuditResponse> findHistory(
            @PathVariable UUID id) {

        return service.findModerationHistory(id);
    }
}
