package com.launchpath.opportunity;

import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OpportunityIntegrationTest {

    @Autowired
    private OpportunityService service;

    @Autowired
    private OpportunityRepository repository;

    private CreateOpportunityRequest createRequest() {
        return new CreateOpportunityRequest(
                "Integration Test Intern",
                "Testing PostgreSQL integration.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                "LaunchPath Integration Test",
                "https://example.com/integration",
                LocalDate.of(2027, 6, 15)
        );
    }

    @Test
    void createOpportunityPersistsToDatabase() {

        OpportunityResponse response =
                service.create(createRequest());

        assertNotNull(response.id());

        Opportunity saved = repository.findById(response.id())
                .orElseThrow();

        assertEquals("Integration Test Intern", saved.getTitle());
        assertEquals(
                "LaunchPath Integration Test",
                saved.getOrganizationName()
        );
    }

    @Test
    void findByIdRetrievesOpportunityFromDatabase() {

        OpportunityResponse created =
                service.create(createRequest());

        OpportunityResponse found =
                service.findById(created.id());

        assertEquals(created.id(), found.id());
        assertEquals(
                "Integration Test Intern",
                found.title()
        );
    }

    @Test
    void updateOpportunityPersistsChangesToDatabase() {

        OpportunityResponse created =
                service.create(createRequest());

        UpdateOpportunityRequest updateRequest =
                new UpdateOpportunityRequest(
                        "Updated Integration Test Intern",
                        "Updated integration test description.",
                        "Software Engineering",
                        OpportunityType.INTERNSHIP,
                        WorkMode.REMOTE,
                        "Updated Test Company",
                        "https://example.com/updated",
                        LocalDate.of(2027, 7, 15)
                );

        OpportunityResponse updated =
                service.update(created.id(), updateRequest);

        Opportunity saved = repository.findById(created.id())
                .orElseThrow();

        assertEquals(
                "Updated Integration Test Intern",
                saved.getTitle()
        );

        assertEquals(
                "Updated Test Company",
                saved.getOrganizationName()
        );

        assertEquals(WorkMode.REMOTE, updated.workMode());
    }

    @Test
    void deleteOpportunityRemovesItFromDatabase() {

        OpportunityResponse created =
                service.create(createRequest());

        UUID id = created.id();

        assertTrue(repository.existsById(id));

        service.delete(id);

        assertFalse(repository.existsById(id));
    }

    @Test
    void combinedFiltersReturnOnlyMatchingOpportunitiesFromDatabase() {
        // Create an internship that is hybrid.
        service.create(createRequest());

        // Create a research opportunity that is remote.
        CreateOpportunityRequest researchRequest =
                new CreateOpportunityRequest(
                        "Remote Research Opportunity",
                        "Researching software systems.",
                        "Computer Science",
                        OpportunityType.RESEARCH,
                        WorkMode.REMOTE,
                        "Research Test Organization",
                        "https://example.com/research",
                        LocalDate.of(2027, 8, 15)
                );

        service.create(researchRequest);

        // Find internships that are hybrid and have UNKNOWN availability.
        var internshipResults = service.findAll(
                0,
                10,
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN
        );

        assertEquals(1, internshipResults.totalElements());
        assertEquals(
                "Integration Test Intern",
                internshipResults.content().get(0).title()
        );

        // Find research opportunities that are remote and have UNKNOWN availability.
        var researchResults = service.findAll(
                0,
                10,
                OpportunityType.RESEARCH,
                WorkMode.REMOTE,
                AvailabilityStatus.UNKNOWN
        );

        assertEquals(1, researchResults.totalElements());
        assertEquals(
                "Remote Research Opportunity",
                researchResults.content().get(0).title()
        );
    }

    @Test
    void combinedFiltersReturnEmptyResultsWhenNoOpportunityMatches() {
        service.create(createRequest());

        var results = service.findAll(
                0,
                10,
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                AvailabilityStatus.UNKNOWN
        );

        assertEquals(0, results.totalElements());
        assertTrue(results.content().isEmpty());
    }

}
