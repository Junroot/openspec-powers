package com.example.catalog.referral;

import java.time.Instant;

public record ReferralResponse(long id, String status, Instant createdAt, String title, int rating, String label, int priority, int attempts, Long itemId) {

    static ReferralResponse from(Referral value) {
        return new ReferralResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getLabel(), value.getPriority(), value.getAttempts(), value.getItemId());
    }
}
