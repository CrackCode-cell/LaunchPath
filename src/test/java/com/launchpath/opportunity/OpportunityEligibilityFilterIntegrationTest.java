package com.launchpath.opportunity;

import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OpportunityEligibilityFilterIntegrationTest {

    @Autowired
    private OpportunityService service;

    @Autowired
    private OpportunityRepository repository;

    @Autowired
    private OrganizationRepository organizationRepository;

    private UUID createApprovedOpportunity(
            String title,
            Set<String> classYears,
            Set<String> majors
    ) {
        Organization organization = organizationRepository.save(
                new Organization(
                        title + " Organization",
                        "https://example.com",
                        "Eligibility filter integration test"
                )
        );

        Opportunity opportunity = new Opportunity(
                title,
                "Testing student eligibility filters.",
                "Technology",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getName(),
                "https://example.com/apply",
                LocalDate.of(2027, 6, 15)
        );

        opportunity.setOrganization(organization);

        opportunity.updateEligibility(
                classYears,
                majors,
                null,
                EligibilityStatus.VERIFIED,
                LocalDate.of(2026, 12, 11),
                "https://example.com/eligibility"
        );

        Opportunity saved = repository.save(opportunity);

        service.approve(saved.getId());

        return saved.getId();
    }


    private UUID createApprovedOpportunityWithDeadline(
            String title,
            LocalDate deadline
    ) {
        Organization organization = organizationRepository.save(
                new Organization(
                        title + " Organization",
                        "https://example.com",
                        "Availability filter integration test"
                )
        );

        Opportunity opportunity = new Opportunity(
                title,
                "Testing default availability filtering.",
                "Technology",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getName(),
                "https://example.com/apply",
                deadline
        );

        opportunity.setOrganization(organization);

        Opportunity saved = repository.save(opportunity);
        service.approve(saved.getId());
        return saved.getId();
    }

    @Test
    void classYearFilterReturnsOnlyMatchingOpportunities() {
        UUID freshmanOpportunity = createApprovedOpportunity(
                "Freshman Software Internship",
                Set.of("FRESHMAN"),
                Set.of("Computer Science")
        );

        createApprovedOpportunity(
                "Sophomore Software Internship",
                Set.of("SOPHOMORE"),
                Set.of("Computer Science")
        );

        var results = service.findAll(
                0, 10, null, null, null,
                null, "FRESHMAN", null,
                "title", "asc"
        );

        assertEquals(1, results.totalElements());
        assertEquals(
                freshmanOpportunity,
                results.content().get(0).id()
        );
    }

    @Test
    void majorFilterIgnoresCapitalizationAndExtraSpaces() {
        UUID computerScienceOpportunity = createApprovedOpportunity(
                "Computer Science Internship",
                Set.of("FRESHMAN"),
                Set.of("Computer Science")
        );

        createApprovedOpportunity(
                "Data Science Internship",
                Set.of("FRESHMAN"),
                Set.of("Data Science")
        );

        var results = service.findAll(
                0, 10, null, null, null,
                null, null, "  COMPUTER SCIENCE  ",
                "title", "asc"
        );

        assertEquals(1, results.totalElements());
        assertEquals(
                computerScienceOpportunity,
                results.content().get(0).id()
        );
    }

    @Test
    void combinedEligibilityFiltersReturnOnlyMatchingOpportunities() {
        UUID matchingOpportunity = createApprovedOpportunity(
                "Freshman Computer Science Internship",
                Set.of("FRESHMAN"),
                Set.of("Computer Science")
        );

        createApprovedOpportunity(
                "Freshman Mathematics Internship",
                Set.of("FRESHMAN"),
                Set.of("Mathematics")
        );

        createApprovedOpportunity(
                "Sophomore Computer Science Internship",
                Set.of("SOPHOMORE"),
                Set.of("Computer Science")
        );

        var results = service.findAll(
                0, 10, null, null, null,
                null, "FRESHMAN", "Computer Science",
                "title", "asc"
        );

        assertEquals(1, results.totalElements());
        assertEquals(
                matchingOpportunity,
                results.content().get(0).id()
        );
    }


    @Test
    void publicSearchOnlyReturnsApprovedOpportunities() {
        UUID approvedId = createApprovedOpportunity(
                "Approved Software Engineering Internship",
                Set.of("FRESHMAN"),
                Set.of("Computer Science")
        );

        Organization organization = organizationRepository.save(
                new Organization(
                        "Pending Test Organization",
                        "https://example.com",
                        "Pending opportunity visibility test"
                )
        );

        Opportunity pending = new Opportunity(
                "Pending Software Engineering Internship",
                "This opportunity has not been reviewed.",
                "Technology",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getName(),
                "https://example.com/apply",
                LocalDate.of(2027, 6, 15)
        );

        pending.setOrganization(organization);
        repository.save(pending);

        var results = service.findAll(
                0, 10, null, null, null,
                "Software Engineering", "title", "asc"
        );

        assertEquals(1, results.totalElements());
        assertEquals(approvedId, results.content().get(0).id());
        assertEquals(
                "Approved Software Engineering Internship",
                results.content().get(0).title()
        );
    }


    private UUID createApprovedSearchOpportunity(
            String title,
            String description,
            String organizationName
    ) {
        Organization organization = organizationRepository.save(
                new Organization(
                        organizationName,
                        "https://example.com",
                        "Search integration test"
                )
        );

        Opportunity opportunity = new Opportunity(
                title,
                description,
                "Technology",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getName(),
                "https://example.com/apply",
                LocalDate.of(2027, 6, 15)
        );

        opportunity.setOrganization(organization);
        Opportunity saved = repository.save(opportunity);
        service.approve(saved.getId());
        return saved.getId();
    }


    @Test
    void publicSearchMatchesTitleDescriptionAndOrganizationName() {
        UUID titleMatch = createApprovedSearchOpportunity(
                "Quantum Systems Internship",
                "General engineering work.",
                "Example Organization"
        );

        UUID descriptionMatch = createApprovedSearchOpportunity(
                "Software Internship",
                "Build accessible data dashboards.",
                "Example Organization"
        );

        UUID organizationMatch = createApprovedSearchOpportunity(
                "Research Internship",
                "General research work.",
                "Northstar Robotics"
        );

        var titleResults = service.findAll(
                0, 10, null, null, null,
                "  QUANTUM SYSTEMS  ", "title", "asc"
        );

        var descriptionResults = service.findAll(
                0, 10, null, null, null,
                "ACCESSIBLE DATA", "title", "asc"
        );

        var organizationResults = service.findAll(
                0, 10, null, null, null,
                "northstar robotics", "title", "asc"
        );

        assertEquals(1, titleResults.totalElements());
        assertEquals(titleMatch, titleResults.content().get(0).id());

        assertEquals(1, descriptionResults.totalElements());
        assertEquals(descriptionMatch, descriptionResults.content().get(0).id());

        assertEquals(1, organizationResults.totalElements());
        assertEquals(organizationMatch, organizationResults.content().get(0).id());
    }


    @Test
    void defaultPublicSearchExcludesOverdueOpportunitiesButExplicitStatusFilterWorks() {
        UUID overdueId = createApprovedOpportunityWithDeadline(
                "Overdue Unknown Internship",
                LocalDate.now().minusDays(1)
        );

        UUID futureId = createApprovedOpportunityWithDeadline(
                "Future Unknown Internship",
                LocalDate.now().plusDays(10)
        );

        var defaultResults = service.findAll(
                0, 10, null, null, null,
                null, null, null,
                "title", "asc"
        );

        assertEquals(1, defaultResults.totalElements());
        assertEquals(futureId, defaultResults.content().get(0).id());

        var explicitUnknownResults = service.findAll(
                0, 10, null, null, AvailabilityStatus.UNKNOWN,
                null, null, null,
                "title", "asc"
        );

        assertEquals(2, explicitUnknownResults.totalElements());
        assertEquals(
                true,
                explicitUnknownResults.content().stream()
                        .anyMatch(opportunity -> opportunity.id().equals(overdueId))
        );
    }

}
