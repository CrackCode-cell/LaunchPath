package com.launchpath.student;

import com.launchpath.opportunity.*;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SavedOpportunityIntegrationTest {

    @Autowired
    private SavedOpportunityService savedOpportunityService;

    @Autowired
    private OpportunityService opportunityService;

    @Autowired
    private OrganizationRepository organizationRepository;

    private UUID createOpportunity(boolean approved) {
        Organization organization = organizationRepository.save(
            new Organization(
                "Saved Opportunity Test Organization",
                "https://example.com",
                "Integration test organization"
            )
        );

        CreateOpportunityRequest request = new CreateOpportunityRequest(
            "Saved Opportunity Integration Test",
            "Testing saved opportunities.",
            "Computer Science",
            OpportunityType.INTERNSHIP,
            WorkMode.REMOTE,
            organization.getId(),
            "https://example.com/apply",
            LocalDate.of(2027, 6, 15)
        );

        OpportunityResponse created = opportunityService.create(request);

        if (approved) {
            opportunityService.approve(created.id());
        }

        return created.id();
    }

    @Test
    void studentCanSaveAndRetrieveApprovedOpportunity() {
        UUID id = createOpportunity(true);

        savedOpportunityService.saveOpportunity("student-one", id);

        var saved = savedOpportunityService.getSavedOpportunities("student-one");

        assertEquals(1, saved.size());
        assertEquals(id, saved.get(0).id());
    }

    @Test
    void duplicateSaveDoesNotCreateAnotherSavedOpportunity() {
        UUID id = createOpportunity(true);

        savedOpportunityService.saveOpportunity("student-one", id);
        savedOpportunityService.saveOpportunity("student-one", id);

        assertEquals(
            1,
            savedOpportunityService.getSavedOpportunities("student-one").size()
        );
    }

    @Test
    void studentsCanOnlyRetrieveTheirOwnSavedOpportunities() {
        UUID id = createOpportunity(true);

        savedOpportunityService.saveOpportunity("student-one", id);

        assertEquals(
            1,
            savedOpportunityService.getSavedOpportunities("student-one").size()
        );

        assertTrue(
            savedOpportunityService.getSavedOpportunities("student-two").isEmpty()
        );
    }

    @Test
    void removingSavedOpportunityOnlyAffectsRequestingStudent() {
        UUID id = createOpportunity(true);

        savedOpportunityService.saveOpportunity("student-one", id);
        savedOpportunityService.saveOpportunity("student-two", id);

        savedOpportunityService.removeSavedOpportunity("student-one", id);

        assertTrue(
            savedOpportunityService.getSavedOpportunities("student-one").isEmpty()
        );

        assertEquals(
            1,
            savedOpportunityService.getSavedOpportunities("student-two").size()
        );
    }

    @Test
    void studentCannotSaveUnapprovedOpportunity() {
        UUID id = createOpportunity(false);

        assertThrows(
            ResponseStatusException.class,
            () -> savedOpportunityService.saveOpportunity("student-one", id)
        );

        assertTrue(
            savedOpportunityService.getSavedOpportunities("student-one").isEmpty()
        );
    }
}
