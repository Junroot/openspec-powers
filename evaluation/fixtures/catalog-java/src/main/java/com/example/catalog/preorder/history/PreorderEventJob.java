package com.example.catalog.preorder.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PreorderEventJob {

    private static final Logger log = LoggerFactory.getLogger(PreorderEventJob.class);

    private final PreorderEventService preorderEventService;

    public PreorderEventJob(PreorderEventService preorderEventService) {
        this.preorderEventService = preorderEventService;
    }

    @Scheduled(cron = "0 18 5 * * *")
    public void run() {
        int touched = preorderEventService.sweep();
        log.info("Preorder event sweep touched {} rows", touched);
    }
}
