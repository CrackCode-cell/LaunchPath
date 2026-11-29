package com.launchpath.opportunity;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class OpportunityService {

    private final OpportunityRepository repository;

    public OpportunityService(OpportunityRepository repository) {
        this.repository = repository;
    }

    public List<OpportunityResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    public OpportunityResponse findById(UUID id) {

        Opportunity opportunity = repository.findById(id)
                .orElseThrow(() -> new OpportunityNotFoundException(id));

        return OpportunityResponse.from(opportunity);
    }
}
