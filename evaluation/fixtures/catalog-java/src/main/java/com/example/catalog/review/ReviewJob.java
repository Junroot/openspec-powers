package com.example.catalog.review;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReviewJob {

    private static final Logger log = LoggerFactory.getLogger(ReviewJob.class);

    private final ReviewService reviewService;

    public ReviewJob(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Scheduled(cron = "0 13 4 * * *")
    public void run() {
        int touched = reviewService.sweep();
        log.info("Review sweep touched {} rows", touched);
    }
}
