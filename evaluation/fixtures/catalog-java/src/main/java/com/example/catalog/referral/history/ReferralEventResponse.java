package com.example.catalog.referral.history;

import java.time.Instant;

public record ReferralEventResponse(long id, String status, Instant createdAt, String label, String reason, boolean active, long weightGrams, Long itemId) {

    static ReferralEventResponse from(ReferralEvent value) {
        return new ReferralEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getReason(), value.isActive(), value.getWeightGrams(), value.getItemId());
    }
}
