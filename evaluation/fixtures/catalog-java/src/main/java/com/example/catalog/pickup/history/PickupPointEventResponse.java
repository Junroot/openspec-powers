package com.example.catalog.pickup.history;

import java.time.Instant;

public record PickupPointEventResponse(long id, String status, Instant createdAt, int priority, boolean active, int attempts) {

    static PickupPointEventResponse from(PickupPointEvent value) {
        return new PickupPointEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPriority(), value.isActive(), value.getAttempts());
    }
}
