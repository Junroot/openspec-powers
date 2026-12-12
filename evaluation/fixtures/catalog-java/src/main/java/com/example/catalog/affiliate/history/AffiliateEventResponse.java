package com.example.catalog.affiliate.history;

import java.time.Instant;

public record AffiliateEventResponse(long id, String status, Instant createdAt, int rating, String channel, int priority, String reference) {

    static AffiliateEventResponse from(AffiliateEvent value) {
        return new AffiliateEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getPriority(), value.getReference());
    }
}
