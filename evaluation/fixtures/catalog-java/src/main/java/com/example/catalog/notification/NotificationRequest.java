package com.example.catalog.notification;

public record NotificationRequest(String channel, long amountCents, String locale, int attempts, long weightGrams, Long itemId) {
}
