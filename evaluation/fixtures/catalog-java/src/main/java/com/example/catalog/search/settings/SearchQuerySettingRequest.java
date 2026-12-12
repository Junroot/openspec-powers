package com.example.catalog.search.settings;

public record SearchQuerySettingRequest(int rating, String region, String source, long weightGrams, Long itemId) {
}
