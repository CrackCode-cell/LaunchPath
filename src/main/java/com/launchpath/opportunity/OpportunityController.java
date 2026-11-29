package com.launchpath.opportunity;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityService service;

    public OpportunityController(OpportunityService service) {
        this.service = service;
    }

    @GetMapping
    public List<OpportunityResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public OpportunityResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @ExceptionHandler(OpportunityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(
            OpportunityNotFoundException exception) {

        return new ErrorResponse(exception.getMessage());
    }

    public record ErrorResponse(String message) {
    }
}
