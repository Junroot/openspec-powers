package com.example.catalog.support.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SupportTicketEventJob {

    private static final Logger log = LoggerFactory.getLogger(SupportTicketEventJob.class);

    private final SupportTicketEventService supportTicketEventService;

    public SupportTicketEventJob(SupportTicketEventService supportTicketEventService) {
        this.supportTicketEventService = supportTicketEventService;
    }

    @Scheduled(cron = "0 48 2 * * *")
    public void run() {
        int touched = supportTicketEventService.sweep();
        log.info("Support ticket event sweep touched {} rows", touched);
    }
}
