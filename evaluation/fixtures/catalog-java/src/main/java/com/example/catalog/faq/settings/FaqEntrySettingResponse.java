package com.example.catalog.faq.settings;

import java.time.Instant;

public record FaqEntrySettingResponse(long id, String status, Instant createdAt, int priority, String region, String locale) {

    static FaqEntrySettingResponse from(FaqEntrySetting value) {
        return new FaqEntrySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPriority(), value.getRegion(), value.getLocale());
    }
}
