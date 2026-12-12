package com.example.catalog.inventory;

public record StockLevelResponse(long itemId, int onHand, int reserved, int available) {
}
