package com.example.catalog.notification.history;

public record NotificationEventRequest(String channel, String reason, long amountCents, String source) {
}
