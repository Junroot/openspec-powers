package com.example.catalog.analytics.history;

import java.time.Instant;

public record AnalyticsEventEventResponse(long id, String status, Instant createdAt, String channel, int priority, String region, boolean active) {

    static AnalyticsEventEventResponse from(AnalyticsEventEvent value) {
        return new AnalyticsEventEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getPriority(), value.getRegion(), value.isActive());
    }
}
