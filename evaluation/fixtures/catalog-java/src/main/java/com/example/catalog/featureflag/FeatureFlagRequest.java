package com.example.catalog.featureflag;

public record FeatureFlagRequest(String title, long points, int priority, int attempts) {
}
