package com.example.catalog.loyalty.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LoyaltyEventJob {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyEventJob.class);

    private final LoyaltyEventService loyaltyEventService;

    public LoyaltyEventJob(LoyaltyEventService loyaltyEventService) {
        this.loyaltyEventService = loyaltyEventService;
    }

    @Scheduled(cron = "0 27 4 * * *")
    public void run() {
        int touched = loyaltyEventService.sweep();
        log.info("Loyalty account event sweep touched {} rows", touched);
    }
}
