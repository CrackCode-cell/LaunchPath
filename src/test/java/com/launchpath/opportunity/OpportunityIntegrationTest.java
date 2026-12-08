package com.launchpath.opportunity;

import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;
import com.launchpath.organization.OrganizationNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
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

    @Autowired
    private OrganizationRepository organizationRepository;

    private UUID createOrganization(String name) {
        Organization organization = new Organization(
                name,
                "https://example.com",
                "Integration test organization"
        );

        Organization saved = organizationRepository.save(organization);
        return saved.getId();
    }

    private CreateOpportunityRequest createRequest() {
        UUID organizationId = createOrganization(
                "LaunchPath Integration Test"
        );

        return createRequest(organizationId);
    }

    private CreateOpportunityRequest createRequest(UUID organizationId) {
        return new CreateOpportunityRequest(
                "Integration Test Intern",
                "Testing PostgreSQL integration.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                organizationId,
                "https://example.com/integration",
                LocalDate.of(2027, 6, 15)
        );
    }

    @Test
    void createOpportunityPersistsToDatabase() {
        OpportunityResponse response = service.create(createRequest());

        assertNotNull(response.id());

        Opportunity saved = repository.findById(response.id())
                .orElseThrow();

        assertEquals("Integration Test Intern", saved.getTitle());

        assertEquals(
                "LaunchPath Integration Test",
                saved.getOrganizationName()
        );

        assertNotNull(saved.getOrganization());
        assertNotNull(saved.getOrganization().getId());
        assertEquals(ReviewStatus.PENDING, saved.getReviewStatus());
    }

    @Test
    void findByIdRetrievesOpportunityFromDatabase() {
        OpportunityResponse created = service.create(createRequest());

                service.approve(created.id());
OpportunityResponse found = service.findById(created.id());

        assertEquals(created.id(), found.id());
        assertEquals("Integration Test Intern", found.title());
    }

    @Test
    void updateOpportunityPersistsChangesToDatabase() {
        OpportunityResponse created = service.create(createRequest());

        UUID updatedOrganizationId = createOrganization(
                "Updated Test Company"
        );

        UpdateOpportunityRequest updateRequest =
                new UpdateOpportunityRequest(
                        "Updated Integration Test Intern",
                        "Updated integration test description.",
                        "Software Engineering",
                        OpportunityType.INTERNSHIP,
                        WorkMode.REMOTE,
                        updatedOrganizationId,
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

        assertEquals(
                updatedOrganizationId,
                saved.getOrganization().getId()
        );

        assertEquals(WorkMode.REMOTE, updated.workMode());
    }

    @Test
    void deleteOpportunityRemovesItFromDatabase() {
        OpportunityResponse created = service.create(createRequest());

        UUID id = created.id();

        assertTrue(repository.existsById(id));

        service.delete(id);

        assertFalse(repository.existsById(id));
    }

    @Test
    void combinedFiltersReturnOnlyMatchingOpportunitiesFromDatabase() {
        OpportunityResponse internship = service.create(createRequest());
        service.approve(internship.id());

        UUID researchOrganizationId = createOrganization(
                "Research Test Organization"
        );

        CreateOpportunityRequest researchRequest =
                new CreateOpportunityRequest(
                        "Remote Research Opportunity",
                        "Researching software systems.",
                        "Computer Science",
                        OpportunityType.RESEARCH,
                        WorkMode.REMOTE,
                        researchOrganizationId,
                        "https://example.com/research",
                        LocalDate.of(2027, 8, 15)
                );

        OpportunityResponse research = service.create(researchRequest);
        service.approve(research.id());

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

    @Test
    void findByOrganizationIdReturnsMatchingOpportunitiesFromDatabase() {
        UUID organizationId = createOrganization(
                "Organization Retrieval Test"
        );

        OpportunityResponse created = service.create(createRequest(organizationId));
        service.approve(created.id());

        List<OpportunityResponse> results =
                service.findByOrganizationId(organizationId);

        assertEquals(1, results.size());

        assertEquals(
                "Integration Test Intern",
                results.get(0).title()
        );

        assertEquals(
                "Organization Retrieval Test",
                results.get(0).organizationName()
        );
    }

    @Test
    void findByOrganizationIdReturnsEmptyListWhenOrganizationHasNoOpportunities() {
        UUID organizationId = createOrganization(
                "Organization Without Opportunities"
        );

        List<OpportunityResponse> results =
                service.findByOrganizationId(organizationId);

        assertTrue(results.isEmpty());
    }

    @Test
    void findByOrganizationIdThrowsWhenOrganizationDoesNotExist() {
        UUID nonexistentId = UUID.randomUUID();

        assertThrows(
                OrganizationNotFoundException.class,
                () -> service.findByOrganizationId(nonexistentId)
        );
    }

    // Administrative review integration tests

    @Test
    void findPendingReturnsOnlyPendingOpportunities() {
        OpportunityResponse first = service.create(createRequest());
        OpportunityResponse second = service.create(createRequest());

        service.approve(first.id());

        var results = service.findPending(0, 10);

        assertEquals(1, results.totalElements());
        assertEquals(second.id(), results.content().get(0).id());
    }

    @Test
    void approveOpportunityUpdatesReviewStatusInDatabase() {
        OpportunityResponse created = service.create(createRequest());

        service.approve(created.id());

        Opportunity saved = repository.findById(created.id())
                .orElseThrow();

        assertEquals(ReviewStatus.APPROVED, saved.getReviewStatus());
    }

    @Test
    void rejectOpportunityUpdatesReviewStatusInDatabase() {
        OpportunityResponse created = service.create(createRequest());

        service.reject(created.id());

        Opportunity saved = repository.findById(created.id())
                .orElseThrow();

        assertEquals(ReviewStatus.REJECTED, saved.getReviewStatus());
    }

    @Test
    void cannotApproveOpportunityThatHasAlreadyBeenReviewed() {
        OpportunityResponse created = service.create(createRequest());

        service.approve(created.id());

        assertThrows(
                IllegalStateException.class,
                () -> service.approve(created.id())
        );
    }

    @Test
    void cannotRejectOpportunityThatHasAlreadyBeenReviewed() {
        OpportunityResponse created = service.create(createRequest());

        service.reject(created.id());

        assertThrows(
                IllegalStateException.class,
                () -> service.reject(created.id())
        );
    }
}
