package com.example.catalog.survey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SurveyJob {

    private static final Logger log = LoggerFactory.getLogger(SurveyJob.class);

    private final SurveyService surveyService;

    public SurveyJob(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    @Scheduled(cron = "0 52 4 * * *")
    public void run() {
        int touched = surveyService.sweep();
        log.info("Survey sweep touched {} rows", touched);
    }
}
