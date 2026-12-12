package com.example.catalog.fraud.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FraudCheckEventJob {

    private static final Logger log = LoggerFactory.getLogger(FraudCheckEventJob.class);

    private final FraudCheckEventService fraudCheckEventService;

    public FraudCheckEventJob(FraudCheckEventService fraudCheckEventService) {
        this.fraudCheckEventService = fraudCheckEventService;
    }

    @Scheduled(cron = "0 36 4 * * *")
    public void run() {
        int touched = fraudCheckEventService.sweep();
        log.info("Fraud check event sweep touched {} rows", touched);
    }
}
