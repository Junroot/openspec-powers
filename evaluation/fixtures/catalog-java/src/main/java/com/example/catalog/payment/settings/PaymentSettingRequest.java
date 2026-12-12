package com.example.catalog.payment.settings;

public record PaymentSettingRequest(String channel, String region, String reason, String locale, String source, Long itemId) {
}
