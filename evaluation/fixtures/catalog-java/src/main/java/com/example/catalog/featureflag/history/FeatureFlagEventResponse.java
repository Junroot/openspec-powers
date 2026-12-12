package com.example.catalog.featureflag.history;

import java.time.Instant;

public record FeatureFlagEventResponse(long id, String status, Instant createdAt, String title, String channel, String locale) {

    static FeatureFlagEventResponse from(FeatureFlagEvent value) {
        return new FeatureFlagEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getChannel(), value.getLocale());
    }
}
