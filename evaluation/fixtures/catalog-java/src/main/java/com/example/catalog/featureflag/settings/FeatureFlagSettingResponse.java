package com.example.catalog.featureflag.settings;

import java.time.Instant;

public record FeatureFlagSettingResponse(long id, String status, Instant createdAt, String note, int quantity, String region, String reference, int attempts, Long itemId) {

    static FeatureFlagSettingResponse from(FeatureFlagSetting value) {
        return new FeatureFlagSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getRegion(), value.getReference(), value.getAttempts(), value.getItemId());
    }
}
