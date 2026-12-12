package com.example.catalog.marketplace;

import java.time.Instant;

public record ListingResponse(long id, String status, Instant createdAt, String title, Long customerId, int attempts, Long itemId) {

    static ListingResponse from(Listing value) {
        return new ListingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getCustomerId(), value.getAttempts(), value.getItemId());
    }
}
