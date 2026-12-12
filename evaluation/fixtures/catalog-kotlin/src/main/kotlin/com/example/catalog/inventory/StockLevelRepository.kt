package com.example.catalog.inventory

import org.springframework.data.jpa.repository.JpaRepository

interface StockLevelRepository : JpaRepository<StockLevel, Long> {
    fun findByWarehouseIdAndItemId(warehouseId: Long, itemId: Long): StockLevel?

    fun findByItemId(itemId: Long): List<StockLevel>

    fun findByQuantityLessThan(threshold: Int): List<StockLevel>
}
