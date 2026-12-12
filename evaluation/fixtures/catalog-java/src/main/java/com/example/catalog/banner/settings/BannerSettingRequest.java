package com.example.catalog.banner.settings;

public record BannerSettingRequest(String title, String note, String channel, Long customerId, String source) {
}
