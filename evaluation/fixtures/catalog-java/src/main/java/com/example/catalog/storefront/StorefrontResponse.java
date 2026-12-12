package com.example.catalog.storefront;

import java.time.Instant;

public record StorefrontResponse(long id, String status, Instant createdAt, String title, String region, Long customerId, boolean active) {

    static StorefrontResponse from(Storefront value) {
        return new StorefrontResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRegion(), value.getCustomerId(), value.isActive());
    }
}
