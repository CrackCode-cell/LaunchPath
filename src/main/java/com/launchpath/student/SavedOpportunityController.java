package com.launchpath.student;

import com.launchpath.opportunity.OpportunityResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/student/me/saved-opportunities")
public class SavedOpportunityController {

    private final SavedOpportunityService savedOpportunityService;

    public SavedOpportunityController(
            SavedOpportunityService savedOpportunityService) {
        this.savedOpportunityService = savedOpportunityService;
    }

    @GetMapping
    public List<OpportunityResponse> getSavedOpportunities(
            @AuthenticationPrincipal Jwt jwt) {
        return savedOpportunityService.getSavedOpportunities(
            jwt.getSubject()
        );
    }

    @PutMapping("/{opportunityId}")
    public ResponseEntity<Void> saveOpportunity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID opportunityId) {
        savedOpportunityService.saveOpportunity(
            jwt.getSubject(),
            opportunityId
        );
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{opportunityId}")
    public ResponseEntity<Void> removeSavedOpportunity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID opportunityId) {
        savedOpportunityService.removeSavedOpportunity(
            jwt.getSubject(),
            opportunityId
        );
        return ResponseEntity.noContent().build();
    }
}
