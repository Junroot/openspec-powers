package com.example.catalog.notification.settings;

import java.time.Instant;

public record NotificationSettingResponse(long id, String status, Instant createdAt, long points, String reason, long amountCents) {

    static NotificationSettingResponse from(NotificationSetting value) {
        return new NotificationSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getReason(), value.getAmountCents());
    }
}
