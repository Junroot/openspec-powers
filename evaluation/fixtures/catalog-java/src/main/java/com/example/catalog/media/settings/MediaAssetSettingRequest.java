package com.example.catalog.media.settings;

public record MediaAssetSettingRequest(String label, int priority, String reason, Long customerId, long weightGrams, Long itemId) {
}
