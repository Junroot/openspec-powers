package com.example.catalog.rating.history;

import java.time.Instant;

public record RatingSummaryEventResponse(long id, String status, Instant createdAt, String note, int rating, int quantity, Long customerId, boolean active) {

    static RatingSummaryEventResponse from(RatingSummaryEvent value) {
        return new RatingSummaryEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getRating(), value.getQuantity(), value.getCustomerId(), value.isActive());
    }
}
