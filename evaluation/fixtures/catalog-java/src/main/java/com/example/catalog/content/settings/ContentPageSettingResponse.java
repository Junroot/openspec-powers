package com.example.catalog.content.settings;

import java.time.Instant;

public record ContentPageSettingResponse(long id, String status, Instant createdAt, String title, int priority, String source, long weightGrams) {

    static ContentPageSettingResponse from(ContentPageSetting value) {
        return new ContentPageSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPriority(), value.getSource(), value.getWeightGrams());
    }
}
