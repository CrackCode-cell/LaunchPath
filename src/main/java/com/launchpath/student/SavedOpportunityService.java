package com.launchpath.student;

import com.launchpath.opportunity.Opportunity;
import com.launchpath.opportunity.OpportunityRepository;
import com.launchpath.opportunity.OpportunityResponse;
import com.launchpath.opportunity.ReviewStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SavedOpportunityService {

    private final SavedOpportunityRepository savedOpportunityRepository;
    private final OpportunityRepository opportunityRepository;

    public SavedOpportunityService(
            SavedOpportunityRepository savedOpportunityRepository,
            OpportunityRepository opportunityRepository) {
        this.savedOpportunityRepository = savedOpportunityRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getSavedOpportunities(String clerkUserId) {
        return savedOpportunityRepository
            .findAllByClerkUserIdOrderBySavedAtDesc(clerkUserId)
            .stream()
            .map(saved -> OpportunityResponse.from(saved.getOpportunity()))
            .toList();
    }

    @Transactional
    public void saveOpportunity(String clerkUserId, UUID opportunityId) {
        if (savedOpportunityRepository.existsByClerkUserIdAndOpportunity_Id(
                clerkUserId, opportunityId)) {
            return;
        }

        Opportunity opportunity = opportunityRepository
            .findByIdAndReviewStatus(opportunityId, ReviewStatus.APPROVED)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Approved opportunity not found"
            ));

        savedOpportunityRepository.save(
            new SavedOpportunity(clerkUserId, opportunity)
        );
    }

    @Transactional
    public void removeSavedOpportunity(String clerkUserId, UUID opportunityId) {
        savedOpportunityRepository.deleteByClerkUserIdAndOpportunity_Id(
            clerkUserId,
            opportunityId
        );
    }
}
