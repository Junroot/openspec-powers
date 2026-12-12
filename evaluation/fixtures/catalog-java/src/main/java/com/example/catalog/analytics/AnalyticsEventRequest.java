package com.example.catalog.analytics;

public record AnalyticsEventRequest(int quantity, String reason, String reference, int attempts, long weightGrams) {
}
