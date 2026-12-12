package com.example.catalog.recommendation;

import java.time.Instant;

public record RecommendationResponse(long id, String status, Instant createdAt, int rating, String channel, String region, long amountCents, Long customerId, Long itemId) {

    static RecommendationResponse from(Recommendation value) {
        return new RecommendationResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getRegion(), value.getAmountCents(), value.getCustomerId(), value.getItemId());
    }
}
