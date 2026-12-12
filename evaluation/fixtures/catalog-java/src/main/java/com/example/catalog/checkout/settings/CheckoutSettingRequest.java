package com.example.catalog.checkout.settings;

public record CheckoutSettingRequest(String region, String locale, String reference, int attempts) {
}
