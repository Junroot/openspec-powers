package com.example.catalog.recommendation.history;

import java.time.Instant;

public record RecommendationEventResponse(long id, String status, Instant createdAt, String label, String reason, long amountCents, String source, Long itemId) {

    static RecommendationEventResponse from(RecommendationEvent value) {
        return new RecommendationEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getReason(), value.getAmountCents(), value.getSource(), value.getItemId());
    }
}
