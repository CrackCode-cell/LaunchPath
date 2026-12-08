package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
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

    // View opportunities awaiting administrative review.
    @GetMapping("/pending")
    public PageResponse<OpportunityResponse> findPending(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(50) int size) {

        return service.findPending(page, size);
    }

    // Approve a pending opportunity.
    @PatchMapping("/{id}/approve")
    public OpportunityResponse approve(@PathVariable UUID id) {
        return service.approve(id);
    }

    // Reject a pending opportunity.
    @PatchMapping("/{id}/reject")
    public OpportunityResponse reject(@PathVariable UUID id) {
        return service.reject(id);
    }
}
