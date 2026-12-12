package com.example.catalog.storefront.settings;

public record StorefrontSettingRequest(String title, long points, String channel, boolean active, String locale) {
}
