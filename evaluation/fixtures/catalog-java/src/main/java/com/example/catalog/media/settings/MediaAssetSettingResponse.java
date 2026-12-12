package com.example.catalog.media.settings;

import java.time.Instant;

public record MediaAssetSettingResponse(long id, String status, Instant createdAt, String label, int priority, String reason, Long customerId, long weightGrams, Long itemId) {

    static MediaAssetSettingResponse from(MediaAssetSetting value) {
        return new MediaAssetSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getPriority(), value.getReason(), value.getCustomerId(), value.getWeightGrams(), value.getItemId());
    }
}
