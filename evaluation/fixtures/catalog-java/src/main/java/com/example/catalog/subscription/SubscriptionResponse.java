package com.example.catalog.subscription;

import java.time.Instant;

public record SubscriptionResponse(long id, String status, Instant createdAt, int rating, int priority, String reason, String reference) {

    static SubscriptionResponse from(Subscription value) {
        return new SubscriptionResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getPriority(), value.getReason(), value.getReference());
    }
}
