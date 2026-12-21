package com.launchpath.opportunity;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
public class OpportunityDeadlineScheduler {

    private final OpportunityDeadlineService deadlineService;

    public OpportunityDeadlineScheduler(
            OpportunityDeadlineService deadlineService
    ) {
        this.deadlineService = deadlineService;
    }

    @Scheduled(cron = "0 0 2 * * *", zone = "UTC")
    public void expirePastDeadlines() {
        deadlineService.expirePastDeadlines(
                LocalDate.now(ZoneOffset.UTC)
        );
    }
}
