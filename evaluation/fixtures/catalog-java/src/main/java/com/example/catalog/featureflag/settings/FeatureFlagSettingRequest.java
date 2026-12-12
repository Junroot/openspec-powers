package com.example.catalog.featureflag.settings;

public record FeatureFlagSettingRequest(String note, int quantity, String region, String reference, int attempts, Long itemId) {
}
