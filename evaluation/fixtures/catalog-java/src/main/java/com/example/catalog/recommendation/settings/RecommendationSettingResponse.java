package com.example.catalog.recommendation.settings;

import java.time.Instant;

public record RecommendationSettingResponse(long id, String status, Instant createdAt, int rating, int quantity, String region, Long itemId) {

    static RecommendationSettingResponse from(RecommendationSetting value) {
        return new RecommendationSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getQuantity(), value.getRegion(), value.getItemId());
    }
}
