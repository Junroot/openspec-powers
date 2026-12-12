package com.example.catalog.marketplace.history;

public record ListingEventRequest(long points, int quantity, int priority, String region, String reason, Long itemId) {
}
