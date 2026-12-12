package com.example.catalog.order;

public record OrderResponse(long id, long itemId, int quantity, long amountWon, String createdAt) {
}
