package com.example.catalog.inventory

data class StockAdjustRequest(val warehouseId: Long, val itemId: Long, val delta: Int)
