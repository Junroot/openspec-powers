package com.example.catalog.cart.history;

import java.time.Instant;

public record CartEventResponse(long id, String status, Instant createdAt, int quantity, String channel, int priority, int attempts) {

    static CartEventResponse from(CartEvent value) {
        return new CartEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getChannel(), value.getPriority(), value.getAttempts());
    }
}
