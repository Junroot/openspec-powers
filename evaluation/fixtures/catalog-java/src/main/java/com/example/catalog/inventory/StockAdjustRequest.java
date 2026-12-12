package com.example.catalog.inventory;

public record StockAdjustRequest(long warehouseId, long itemId, int delta) {
}
