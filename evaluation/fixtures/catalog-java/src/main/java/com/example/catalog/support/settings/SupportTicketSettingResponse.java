package com.example.catalog.support.settings;

import java.time.Instant;

public record SupportTicketSettingResponse(long id, String status, Instant createdAt, int rating, int quantity, String channel, int priority, long weightGrams) {

    static SupportTicketSettingResponse from(SupportTicketSetting value) {
        return new SupportTicketSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getQuantity(), value.getChannel(), value.getPriority(), value.getWeightGrams());
    }
}
