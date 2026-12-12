package com.example.catalog.subscription.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionEventJob {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionEventJob.class);

    private final SubscriptionEventService subscriptionEventService;

    public SubscriptionEventJob(SubscriptionEventService subscriptionEventService) {
        this.subscriptionEventService = subscriptionEventService;
    }

    @Scheduled(cron = "0 7 3 * * *")
    public void run() {
        int touched = subscriptionEventService.sweep();
        log.info("Subscription event sweep touched {} rows", touched);
    }
}
