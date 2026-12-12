package com.example.catalog.rating;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RatingSummaryJob {

    private static final Logger log = LoggerFactory.getLogger(RatingSummaryJob.class);

    private final RatingSummaryService ratingSummaryService;

    public RatingSummaryJob(RatingSummaryService ratingSummaryService) {
        this.ratingSummaryService = ratingSummaryService;
    }

    @Scheduled(cron = "0 44 1 * * *")
    public void run() {
        int touched = ratingSummaryService.sweep();
        log.info("Rating summary sweep touched {} rows", touched);
    }
}
