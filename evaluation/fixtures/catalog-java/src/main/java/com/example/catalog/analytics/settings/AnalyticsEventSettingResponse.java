package com.example.catalog.analytics.settings;

import java.time.Instant;

public record AnalyticsEventSettingResponse(long id, String status, Instant createdAt, long points, String region, boolean active) {

    static AnalyticsEventSettingResponse from(AnalyticsEventSetting value) {
        return new AnalyticsEventSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getRegion(), value.isActive());
    }
}
