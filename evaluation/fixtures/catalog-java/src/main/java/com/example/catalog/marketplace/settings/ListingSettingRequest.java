package com.example.catalog.marketplace.settings;

public record ListingSettingRequest(String note, String channel, String region, int attempts, Long itemId) {
}
