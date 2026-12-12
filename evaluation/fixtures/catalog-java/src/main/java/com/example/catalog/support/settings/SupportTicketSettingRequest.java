package com.example.catalog.support.settings;

public record SupportTicketSettingRequest(int rating, int quantity, String channel, int priority, long weightGrams) {
}
