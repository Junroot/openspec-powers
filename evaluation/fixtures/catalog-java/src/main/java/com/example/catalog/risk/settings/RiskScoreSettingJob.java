package com.example.catalog.risk.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RiskScoreSettingJob {

    private static final Logger log = LoggerFactory.getLogger(RiskScoreSettingJob.class);

    private final RiskScoreSettingService riskScoreSettingService;

    public RiskScoreSettingJob(RiskScoreSettingService riskScoreSettingService) {
        this.riskScoreSettingService = riskScoreSettingService;
    }

    @Scheduled(cron = "0 0 4 * * *")
    public void run() {
        int touched = riskScoreSettingService.sweep();
        log.info("Risk score setting sweep touched {} rows", touched);
    }
}
