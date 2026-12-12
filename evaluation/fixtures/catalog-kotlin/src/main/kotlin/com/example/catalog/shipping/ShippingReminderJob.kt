package com.example.catalog.shipping

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ShippingReminderJob(private val reminderService: ShippingReminderService) {

    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    fun run() {
        reminderService.sendDue()
    }
}
