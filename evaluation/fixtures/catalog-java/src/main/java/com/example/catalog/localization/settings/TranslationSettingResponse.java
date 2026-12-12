package com.example.catalog.localization.settings;

import java.time.Instant;

public record TranslationSettingResponse(long id, String status, Instant createdAt, long points, int quantity, String source, Long itemId) {

    static TranslationSettingResponse from(TranslationSetting value) {
        return new TranslationSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getQuantity(), value.getSource(), value.getItemId());
    }
}
