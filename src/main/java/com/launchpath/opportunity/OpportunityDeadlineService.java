package com.launchpath.opportunity;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class OpportunityDeadlineService {

    private final OpportunityRepository repository;

    public OpportunityDeadlineService(OpportunityRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public int expirePastDeadlines(LocalDate today) {
        List<Opportunity> overdue = repository
                .findByDeadlineBeforeAndAvailabilityStatusIn(
                        today,
                        List.of(
                                AvailabilityStatus.OPEN,
                                AvailabilityStatus.UNKNOWN
                        )
                );

        int expiredCount = 0;

        for (Opportunity opportunity : overdue) {
            if (opportunity.expireIfPastDeadline(today)) {
                expiredCount++;
            }
        }

        repository.saveAll(overdue);
        return expiredCount;
    }
}
