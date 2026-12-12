package com.example.catalog.notification;

import java.time.Instant;

public record NotificationResponse(long id, String status, Instant createdAt, String channel, long amountCents, String locale, int attempts, long weightGrams, Long itemId) {

    static NotificationResponse from(Notification value) {
        return new NotificationResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getAmountCents(), value.getLocale(), value.getAttempts(), value.getWeightGrams(), value.getItemId());
    }
}
