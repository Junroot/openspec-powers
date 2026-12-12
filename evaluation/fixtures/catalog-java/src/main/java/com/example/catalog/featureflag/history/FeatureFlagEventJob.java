package com.example.catalog.featureflag.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FeatureFlagEventJob {

    private static final Logger log = LoggerFactory.getLogger(FeatureFlagEventJob.class);

    private final FeatureFlagEventService featureFlagEventService;

    public FeatureFlagEventJob(FeatureFlagEventService featureFlagEventService) {
        this.featureFlagEventService = featureFlagEventService;
    }

    @Scheduled(cron = "0 55 4 * * *")
    public void run() {
        int touched = featureFlagEventService.sweep();
        log.info("Feature flag event sweep touched {} rows", touched);
    }
}
