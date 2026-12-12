package com.example.catalog.recommendation.settings;

public record RecommendationSettingRequest(int rating, int quantity, String region, Long itemId) {
}
