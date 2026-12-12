package com.example.catalog.analytics.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventSettingJob {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventSettingJob.class);

    private final AnalyticsEventSettingService analyticsEventSettingService;

    public AnalyticsEventSettingJob(AnalyticsEventSettingService analyticsEventSettingService) {
        this.analyticsEventSettingService = analyticsEventSettingService;
    }

    @Scheduled(cron = "0 57 0 * * *")
    public void run() {
        int touched = analyticsEventSettingService.sweep();
        log.info("Analytics event setting sweep touched {} rows", touched);
    }
}
