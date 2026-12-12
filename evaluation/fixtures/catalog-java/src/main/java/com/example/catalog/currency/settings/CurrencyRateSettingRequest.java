package com.example.catalog.currency.settings;

public record CurrencyRateSettingRequest(int rating, int priority, Long customerId, boolean active) {
}
