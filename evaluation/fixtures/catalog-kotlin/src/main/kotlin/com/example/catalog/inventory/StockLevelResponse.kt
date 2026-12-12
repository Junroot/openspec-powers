package com.example.catalog.inventory

data class StockLevelResponse(val warehouseId: Long, val itemId: Long, val quantity: Int) {
    companion object {
        fun from(level: StockLevel) = StockLevelResponse(level.warehouseId, level.itemId, level.quantity)
    }
}
