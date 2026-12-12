package com.example.catalog.recommendation.settings;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecommendationSettingJob {

    private static final Logger log = LoggerFactory.getLogger(RecommendationSettingJob.class);

    private final RecommendationSettingService recommendationSettingService;

    public RecommendationSettingJob(RecommendationSettingService recommendationSettingService) {
        this.recommendationSettingService = recommendationSettingService;
    }

    @Scheduled(cron = "0 19 4 * * *")
    public void run() {
        int touched = recommendationSettingService.sweep();
        log.info("Recommendation setting sweep touched {} rows", touched);
    }
}
