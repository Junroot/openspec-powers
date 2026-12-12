package com.example.catalog.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuditEntryJob {

    private static final Logger log = LoggerFactory.getLogger(AuditEntryJob.class);

    private final AuditEntryService auditEntryService;

    public AuditEntryJob(AuditEntryService auditEntryService) {
        this.auditEntryService = auditEntryService;
    }

    @Scheduled(cron = "0 47 3 * * *")
    public void run() {
        int touched = auditEntryService.sweep();
        log.info("Audit entry sweep touched {} rows", touched);
    }
}
