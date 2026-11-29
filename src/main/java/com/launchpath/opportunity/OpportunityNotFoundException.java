package com.launchpath.opportunity;

import java.util.UUID;

public class OpportunityNotFoundException extends RuntimeException {

    public OpportunityNotFoundException(UUID id) {
        super("Opportunity not found: " + id);
    }
}
