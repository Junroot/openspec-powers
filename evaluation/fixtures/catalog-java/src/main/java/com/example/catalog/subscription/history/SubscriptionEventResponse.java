package com.example.catalog.subscription.history;

import java.time.Instant;

public record SubscriptionEventResponse(long id, String status, Instant createdAt, long points, String reason, long weightGrams) {

    static SubscriptionEventResponse from(SubscriptionEvent value) {
        return new SubscriptionEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getReason(), value.getWeightGrams());
    }
}
