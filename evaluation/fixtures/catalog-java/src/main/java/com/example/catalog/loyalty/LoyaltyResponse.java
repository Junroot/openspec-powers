package com.example.catalog.loyalty;

import java.time.Instant;

public record LoyaltyResponse(long id, String status, Instant createdAt, long points, long amountCents, String locale, int attempts) {

    static LoyaltyResponse from(Loyalty value) {
        return new LoyaltyResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getAmountCents(), value.getLocale(), value.getAttempts());
    }
}
