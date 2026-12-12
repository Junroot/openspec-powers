package com.example.catalog.storefront.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StorefrontEventJob {

    private static final Logger log = LoggerFactory.getLogger(StorefrontEventJob.class);

    private final StorefrontEventService storefrontEventService;

    public StorefrontEventJob(StorefrontEventService storefrontEventService) {
        this.storefrontEventService = storefrontEventService;
    }

    @Scheduled(cron = "0 14 3 * * *")
    public void run() {
        int touched = storefrontEventService.sweep();
        log.info("Storefront event sweep touched {} rows", touched);
    }
}
