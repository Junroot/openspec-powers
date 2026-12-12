package com.example.catalog.subscription.settings;

import java.time.Instant;

public record SubscriptionSettingResponse(long id, String status, Instant createdAt, String title, String label, String channel, Long customerId, String source) {

    static SubscriptionSettingResponse from(SubscriptionSetting value) {
        return new SubscriptionSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getLabel(), value.getChannel(), value.getCustomerId(), value.getSource());
    }
}
