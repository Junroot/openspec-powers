package com.example.catalog.experiment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExperimentJob {

    private static final Logger log = LoggerFactory.getLogger(ExperimentJob.class);

    private final ExperimentService experimentService;

    public ExperimentJob(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @Scheduled(cron = "0 54 4 * * *")
    public void run() {
        int touched = experimentService.sweep();
        log.info("Experiment sweep touched {} rows", touched);
    }
}
