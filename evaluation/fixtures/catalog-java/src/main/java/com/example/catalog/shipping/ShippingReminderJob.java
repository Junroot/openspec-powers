package com.example.catalog.shipping;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ShippingReminderJob {

    private final ShippingReminderService reminderService;

    public ShippingReminderJob(ShippingReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(fixedDelay = 3_600_000)
    public void run() {
        reminderService.sendDue();
    }
}
