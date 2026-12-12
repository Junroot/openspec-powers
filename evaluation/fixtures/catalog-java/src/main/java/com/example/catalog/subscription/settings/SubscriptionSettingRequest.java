package com.example.catalog.subscription.settings;

public record SubscriptionSettingRequest(String title, String label, String channel, Long customerId, String source) {
}
