package com.example.catalog.partner.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PartnerEventJob {

    private static final Logger log = LoggerFactory.getLogger(PartnerEventJob.class);

    private final PartnerEventService partnerEventService;

    public PartnerEventJob(PartnerEventService partnerEventService) {
        this.partnerEventService = partnerEventService;
    }

    @Scheduled(cron = "0 15 3 * * *")
    public void run() {
        int touched = partnerEventService.sweep();
        log.info("Partner event sweep touched {} rows", touched);
    }
}
