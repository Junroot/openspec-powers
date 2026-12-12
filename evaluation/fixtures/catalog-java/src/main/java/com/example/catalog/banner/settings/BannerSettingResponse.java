package com.example.catalog.banner.settings;

import java.time.Instant;

public record BannerSettingResponse(long id, String status, Instant createdAt, String title, String note, String channel, Long customerId, String source) {

    static BannerSettingResponse from(BannerSetting value) {
        return new BannerSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getNote(), value.getChannel(), value.getCustomerId(), value.getSource());
    }
}
