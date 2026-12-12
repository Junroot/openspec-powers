package com.example.catalog.analytics;

import java.time.Instant;

public record AnalyticsEventResponse(long id, String status, Instant createdAt, int quantity, String reason, String reference, int attempts, long weightGrams) {

    static AnalyticsEventResponse from(AnalyticsEvent value) {
        return new AnalyticsEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getReason(), value.getReference(), value.getAttempts(), value.getWeightGrams());
    }
}
