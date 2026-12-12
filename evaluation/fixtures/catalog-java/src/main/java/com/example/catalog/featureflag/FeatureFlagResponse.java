package com.example.catalog.featureflag;

import java.time.Instant;

public record FeatureFlagResponse(long id, String status, Instant createdAt, String title, long points, int priority, int attempts) {

    static FeatureFlagResponse from(FeatureFlag value) {
        return new FeatureFlagResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getPoints(), value.getPriority(), value.getAttempts());
    }
}
