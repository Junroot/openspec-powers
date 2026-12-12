package com.example.catalog.content.history;

import java.time.Instant;

public record ContentPageEventResponse(long id, String status, Instant createdAt, int rating, String channel, String region, Long customerId, boolean active) {

    static ContentPageEventResponse from(ContentPageEvent value) {
        return new ContentPageEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getRegion(), value.getCustomerId(), value.isActive());
    }
}
