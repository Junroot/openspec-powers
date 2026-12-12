package com.example.catalog.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DeliverySlotJob {

    private static final Logger log = LoggerFactory.getLogger(DeliverySlotJob.class);

    private final DeliverySlotService deliverySlotService;

    public DeliverySlotJob(DeliverySlotService deliverySlotService) {
        this.deliverySlotService = deliverySlotService;
    }

    @Scheduled(cron = "0 41 0 * * *")
    public void run() {
        int touched = deliverySlotService.sweep();
        log.info("Delivery slot sweep touched {} rows", touched);
    }
}
