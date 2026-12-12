package com.example.catalog.marketplace;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ListingJob {

    private static final Logger log = LoggerFactory.getLogger(ListingJob.class);

    private final ListingService listingService;

    public ListingJob(ListingService listingService) {
        this.listingService = listingService;
    }

    @Scheduled(cron = "0 34 4 * * *")
    public void run() {
        int touched = listingService.sweep();
        log.info("Listing sweep touched {} rows", touched);
    }
}
