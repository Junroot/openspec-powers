package com.example.catalog.affiliate;

import java.time.Instant;

public record AffiliateResponse(long id, String status, Instant createdAt, int rating, String reason, boolean active, String locale, int attempts, Long itemId) {

    static AffiliateResponse from(Affiliate value) {
        return new AffiliateResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getReason(), value.isActive(), value.getLocale(), value.getAttempts(), value.getItemId());
    }
}
