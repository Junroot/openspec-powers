package com.example.catalog.consent.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ConsentEventJob {

    private static final Logger log = LoggerFactory.getLogger(ConsentEventJob.class);

    private final ConsentEventService consentEventService;

    public ConsentEventJob(ConsentEventService consentEventService) {
        this.consentEventService = consentEventService;
    }

    @Scheduled(cron = "0 18 2 * * *")
    public void run() {
        int touched = consentEventService.sweep();
        log.info("Consent event sweep touched {} rows", touched);
    }
}
