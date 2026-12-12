package com.example.catalog.analytics.history;

public record AnalyticsEventEventRequest(String channel, int priority, String region, boolean active) {
}
