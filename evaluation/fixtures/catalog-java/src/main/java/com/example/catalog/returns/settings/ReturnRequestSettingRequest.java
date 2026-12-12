package com.example.catalog.returns.settings;

public record ReturnRequestSettingRequest(String channel, String reason, String reference, int attempts, Long itemId) {
}
