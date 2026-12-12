package com.example.catalog.order;

import java.time.Instant;

public record OrderResponse(long id, long itemId, int quantity, long amountWon, Instant createdAt) {
}
