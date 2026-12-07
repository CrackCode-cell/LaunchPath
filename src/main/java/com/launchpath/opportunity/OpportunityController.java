package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityService service;

    public OpportunityController(OpportunityService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<OpportunityResponse> findAll(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(50) int size,

            @RequestParam(required = false)
            OpportunityType opportunityType,

            @RequestParam(required = false)
            WorkMode workMode,

            @RequestParam(required = false)
            AvailabilityStatus availabilityStatus) {

        return service.findAll(
                page,
                size,
                opportunityType,
                workMode,
                availabilityStatus
        );
    }

    @GetMapping("/{id}")
    public OpportunityResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityResponse create(
            @Valid @RequestBody CreateOpportunityRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public OpportunityResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOpportunityRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
