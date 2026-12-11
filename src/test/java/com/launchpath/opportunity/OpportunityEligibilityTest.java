package com.launchpath.opportunity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OpportunityEligibilityTest {

    @Test
    void newOpportunityDefaultsToUnknownEligibility() {
        Opportunity opportunity = new Opportunity(
                "Software Engineering Intern",
                "Work on backend projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                "Example Company",
                "https://example.com/apply",
                LocalDate.of(2027, 3, 15)
        );

        assertEquals(
                EligibilityStatus.UNKNOWN,
                opportunity.getEligibilityStatus()
        );

        assertNull(opportunity.getMinimumGpa());
        assertNull(opportunity.getLastVerifiedDate());
        assertNull(opportunity.getSourceUrl());
    }

    @Test
    void updateEligibilityStoresAllEligibilityDetails() {
        Opportunity opportunity = new Opportunity(
                "Software Engineering Intern",
                "Work on backend projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                "Example Company",
                "https://example.com/apply",
                LocalDate.of(2027, 3, 15)
        );

        Set<String> classYears = Set.of("FRESHMAN", "SOPHOMORE");
        Set<String> majors = Set.of("Computer Science", "Software Engineering");
        BigDecimal minimumGpa = new BigDecimal("3.00");
        LocalDate verifiedDate = LocalDate.of(2026, 12, 10);
        String sourceUrl = "https://example.com/eligibility";

        opportunity.updateEligibility(
                classYears,
                majors,
                minimumGpa,
                EligibilityStatus.VERIFIED,
                verifiedDate,
                sourceUrl
        );

        assertEquals(classYears, opportunity.getEligibleClassYears());
        assertEquals(majors, opportunity.getEligibleMajors());
        assertEquals(minimumGpa, opportunity.getMinimumGpa());
        assertEquals(
                EligibilityStatus.VERIFIED,
                opportunity.getEligibilityStatus()
        );
        assertEquals(verifiedDate, opportunity.getLastVerifiedDate());
        assertEquals(sourceUrl, opportunity.getSourceUrl());
    }

    @Test
    void updateEligibilityCanRepresentUnknownEligibility() {
        Opportunity opportunity = new Opportunity(
                "Research Assistant",
                "Assist with research.",
                "Engineering",
                OpportunityType.RESEARCH,
                WorkMode.ON_SITE,
                "Example University",
                "https://example.com/apply",
                null
        );

        opportunity.updateEligibility(
                Set.of(),
                Set.of(),
                null,
                EligibilityStatus.UNKNOWN,
                null,
                null
        );

        assertEquals(EligibilityStatus.UNKNOWN, opportunity.getEligibilityStatus());
        assertEquals(Set.of(), opportunity.getEligibleClassYears());
        assertEquals(Set.of(), opportunity.getEligibleMajors());
        assertNull(opportunity.getMinimumGpa());
    }
}
