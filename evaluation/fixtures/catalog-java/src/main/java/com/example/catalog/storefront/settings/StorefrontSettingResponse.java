package com.example.catalog.storefront.settings;

import java.time.Instant;

public record StorefrontSettingResponse(long id, String status, Instant createdAt, String title, long points, String channel, boolean active, String locale) {

    static StorefrontSettingResponse from(StorefrontSetting value) {
        return new StorefrontSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPoints(), value.getChannel(), value.isActive(), value.getLocale());
    }
}
