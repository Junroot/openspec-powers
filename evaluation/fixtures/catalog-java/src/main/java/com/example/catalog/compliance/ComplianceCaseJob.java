package com.example.catalog.compliance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ComplianceCaseJob {

    private static final Logger log = LoggerFactory.getLogger(ComplianceCaseJob.class);

    private final ComplianceCaseService complianceCaseService;

    public ComplianceCaseJob(ComplianceCaseService complianceCaseService) {
        this.complianceCaseService = complianceCaseService;
    }

    @Scheduled(cron = "0 39 3 * * *")
    public void run() {
        int touched = complianceCaseService.sweep();
        log.info("Compliance case sweep touched {} rows", touched);
    }
}
