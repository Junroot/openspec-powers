package com.example.catalog.inventory

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LowStockService(private val stockLevelRepository: StockLevelRepository) {

    private val log = LoggerFactory.getLogger(LowStockService::class.java)

    @Transactional(readOnly = true)
    fun scan(): Int {
        val low = stockLevelRepository.findByQuantityLessThan(LOW_STOCK_THRESHOLD)
        for (level in low) {
            log.warn("Low stock: item {} has {} left in warehouse {}", level.itemId, level.quantity, level.warehouseId)
        }
        return low.size
    }

    companion object {
        const val LOW_STOCK_THRESHOLD = 5
    }
}
