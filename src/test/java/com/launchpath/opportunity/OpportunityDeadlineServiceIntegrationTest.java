package com.launchpath.opportunity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OpportunityDeadlineServiceIntegrationTest {

    @Autowired
    private OpportunityRepository repository;

    @Autowired
    private OpportunityDeadlineService deadlineService;

    private Opportunity createOpportunity(LocalDate deadline) {
        return repository.saveAndFlush(
                new Opportunity(
                        "Deadline Test Internship",
                        "Testing automatic deadline expiration.",
                        "Computer Science",
                        OpportunityType.INTERNSHIP,
                        WorkMode.REMOTE,
                        "LaunchPath Test Organization",
                        "https://example.com/apply",
                        deadline
                )
        );
    }

    @Test
    void expiresOpportunityWhenDeadlineIsBeforeToday() {
        LocalDate today = LocalDate.of(2026, 12, 21);
        Opportunity opportunity = createOpportunity(today.minusDays(1));

        int expiredCount = deadlineService.expirePastDeadlines(today);

        Opportunity saved = repository.findById(opportunity.getId())
                .orElseThrow();

        assertEquals(1, expiredCount);
        assertEquals(AvailabilityStatus.EXPIRED, saved.getAvailabilityStatus());
    }

    @Test
    void doesNotExpireOpportunityOnItsDeadlineDate() {
        LocalDate today = LocalDate.of(2026, 12, 21);
        Opportunity opportunity = createOpportunity(today);

        int expiredCount = deadlineService.expirePastDeadlines(today);

        Opportunity saved = repository.findById(opportunity.getId())
                .orElseThrow();

        assertEquals(0, expiredCount);
        assertEquals(AvailabilityStatus.UNKNOWN, saved.getAvailabilityStatus());
    }

    @Test
    void doesNotExpireOpportunityWithoutDeadline() {
        LocalDate today = LocalDate.of(2026, 12, 21);
        Opportunity opportunity = createOpportunity(null);

        int expiredCount = deadlineService.expirePastDeadlines(today);

        Opportunity saved = repository.findById(opportunity.getId())
                .orElseThrow();

        assertEquals(0, expiredCount);
        assertEquals(AvailabilityStatus.UNKNOWN, saved.getAvailabilityStatus());
    }

    @Test
    void doesNotExpireOpportunityWithFutureDeadline() {
        LocalDate today = LocalDate.of(2026, 12, 21);
        Opportunity opportunity = createOpportunity(today.plusDays(10));

        int expiredCount = deadlineService.expirePastDeadlines(today);

        Opportunity saved = repository.findById(opportunity.getId())
                .orElseThrow();

        assertEquals(0, expiredCount);
        assertEquals(AvailabilityStatus.UNKNOWN, saved.getAvailabilityStatus());
    }

    @Test
    void doesNotCountAlreadyExpiredOpportunityAgain() {
        LocalDate today = LocalDate.of(2026, 12, 21);
        Opportunity opportunity = createOpportunity(today.minusDays(1));

        int firstRun = deadlineService.expirePastDeadlines(today);
        int secondRun = deadlineService.expirePastDeadlines(today);

        Opportunity saved = repository.findById(opportunity.getId())
                .orElseThrow();

        assertEquals(1, firstRun);
        assertEquals(0, secondRun);
        assertEquals(AvailabilityStatus.EXPIRED, saved.getAvailabilityStatus());
    }
}
