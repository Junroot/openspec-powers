package com.example.catalog.pickup.history;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PickupPointEventJob {

    private static final Logger log = LoggerFactory.getLogger(PickupPointEventJob.class);

    private final PickupPointEventService pickupPointEventService;

    public PickupPointEventJob(PickupPointEventService pickupPointEventService) {
        this.pickupPointEventService = pickupPointEventService;
    }

    @Scheduled(cron = "0 29 2 * * *")
    public void run() {
        int touched = pickupPointEventService.sweep();
        log.info("Pickup point event sweep touched {} rows", touched);
    }
}
