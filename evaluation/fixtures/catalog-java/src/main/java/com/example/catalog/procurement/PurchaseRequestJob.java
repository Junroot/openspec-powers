package com.example.catalog.procurement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PurchaseRequestJob {

    private static final Logger log = LoggerFactory.getLogger(PurchaseRequestJob.class);

    private final PurchaseRequestService purchaseRequestService;

    public PurchaseRequestJob(PurchaseRequestService purchaseRequestService) {
        this.purchaseRequestService = purchaseRequestService;
    }

    @Scheduled(cron = "0 53 4 * * *")
    public void run() {
        int touched = purchaseRequestService.sweep();
        log.info("Purchase request sweep touched {} rows", touched);
    }
}
