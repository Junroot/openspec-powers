package com.example.catalog.seo.settings;

import java.time.Instant;

public record SeoEntrySettingResponse(long id, String status, Instant createdAt, String region, long amountCents, boolean active) {

    static SeoEntrySettingResponse from(SeoEntrySetting value) {
        return new SeoEntrySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRegion(), value.getAmountCents(), value.isActive());
    }
}
