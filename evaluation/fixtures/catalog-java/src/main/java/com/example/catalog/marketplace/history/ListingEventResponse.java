package com.example.catalog.marketplace.history;

import java.time.Instant;

public record ListingEventResponse(long id, String status, Instant createdAt, long points, int quantity, int priority, String region, String reason, Long itemId) {

    static ListingEventResponse from(ListingEvent value) {
        return new ListingEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getQuantity(), value.getPriority(), value.getRegion(), value.getReason(), value.getItemId());
    }
}
