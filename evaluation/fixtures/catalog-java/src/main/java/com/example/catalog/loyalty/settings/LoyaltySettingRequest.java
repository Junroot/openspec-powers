package com.example.catalog.loyalty.settings;

public record LoyaltySettingRequest(long points, String reason, String locale, String reference, long weightGrams) {
}
