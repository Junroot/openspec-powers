package com.example.catalog.inventory

import com.example.catalog.common.web.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StockService(
    private val stockLevelRepository: StockLevelRepository,
    private val warehouseRepository: WarehouseRepository,
) {

    @Transactional
    fun adjust(request: StockAdjustRequest): StockLevelResponse {
        if (!warehouseRepository.existsById(request.warehouseId)) {
            throw NotFoundException("Warehouse", request.warehouseId)
        }
        val level = stockLevelRepository.findByWarehouseIdAndItemId(request.warehouseId, request.itemId)
            ?: StockLevel(request.warehouseId, request.itemId, 0)
        val updated = level.quantity + request.delta
        require(updated >= 0) { "Stock cannot go below zero" }
        level.quantity = updated
        return StockLevelResponse.from(stockLevelRepository.save(level))
    }

    @Transactional(readOnly = true)
    fun levelsFor(itemId: Long): List<StockLevelResponse> =
        stockLevelRepository.findByItemId(itemId).map(StockLevelResponse::from)
}
