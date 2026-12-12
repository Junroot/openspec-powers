package com.example.catalog.recommendation;

public record RecommendationRequest(int rating, String channel, String region, long amountCents, Long customerId, Long itemId) {
}
