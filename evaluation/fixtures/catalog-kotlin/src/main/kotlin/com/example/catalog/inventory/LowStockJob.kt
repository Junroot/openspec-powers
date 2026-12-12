package com.example.catalog.inventory

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class LowStockJob(private val lowStockService: LowStockService) {

    @Scheduled(cron = "0 0 6 * * *")
    fun run() {
        lowStockService.scan()
    }
}
