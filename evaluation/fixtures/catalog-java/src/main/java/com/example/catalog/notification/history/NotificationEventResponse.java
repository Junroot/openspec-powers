package com.example.catalog.notification.history;

import java.time.Instant;

public record NotificationEventResponse(long id, String status, Instant createdAt, String channel, String reason, long amountCents, String source) {

    static NotificationEventResponse from(NotificationEvent value) {
        return new NotificationEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getReason(), value.getAmountCents(), value.getSource());
    }
}
