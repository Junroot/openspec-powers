package com.example.catalog.recommendation.history;

public record RecommendationEventRequest(String label, String reason, long amountCents, String source, Long itemId) {
}
