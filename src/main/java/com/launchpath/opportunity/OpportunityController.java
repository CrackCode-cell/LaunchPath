package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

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
        AvailabilityStatus availabilityStatus,

        @RequestParam(required = false)
        String search,

        @RequestParam(required = false)
        String classYear,

        @RequestParam(required = false)
        String major,

        @RequestParam(defaultValue = "title")
        @Pattern(regexp = "title|deadline") String sortBy,

        @RequestParam(defaultValue = "asc")
        @Pattern(regexp = "(?i)(asc|desc)") String direction
    ) {
        if ((classYear != null && !classYear.isBlank())
            || (major != null && !major.isBlank())) {

            return service.findAll(
                page, size, opportunityType, workMode,
                availabilityStatus, search, classYear, major,
                sortBy, direction
            );
        }

        if (search == null || search.isBlank()) {
            if ("title".equals(sortBy) && "asc".equalsIgnoreCase(direction)) {
                return service.findAll(
                    page, size, opportunityType,
                    workMode, availabilityStatus
                );
            }

            return service.findAll(
                page, size, opportunityType,
                workMode, availabilityStatus, sortBy, direction
            );
        }

        return service.findAll(
            page, size, opportunityType,
            workMode, availabilityStatus, search, sortBy, direction
        );
    }

    @GetMapping("/{id}")
    public OpportunityResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityResponse create(
        @Valid @RequestBody CreateOpportunityRequest request
    ) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public OpportunityResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateOpportunityRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
