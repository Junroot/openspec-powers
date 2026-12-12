package com.example.catalog.storefront.history;

import java.time.Instant;

public record StorefrontEventResponse(long id, String status, Instant createdAt, String channel, String region, int attempts) {

    static StorefrontEventResponse from(StorefrontEvent value) {
        return new StorefrontEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getRegion(), value.getAttempts());
    }
}
