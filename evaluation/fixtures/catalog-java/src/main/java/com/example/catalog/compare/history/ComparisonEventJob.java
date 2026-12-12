package com.example.catalog.compare.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ComparisonEventJob {

    private static final Logger log = LoggerFactory.getLogger(ComparisonEventJob.class);

    private final ComparisonEventService comparisonEventService;

    public ComparisonEventJob(ComparisonEventService comparisonEventService) {
        this.comparisonEventService = comparisonEventService;
    }

    @Scheduled(cron = "0 38 3 * * *")
    public void run() {
        int touched = comparisonEventService.sweep();
        log.info("Comparison event sweep touched {} rows", touched);
    }
}
