package com.example.catalog.returns.settings;

import java.time.Instant;

public record ReturnRequestSettingResponse(long id, String status, Instant createdAt, String channel, String reason, String reference, int attempts, Long itemId) {

    static ReturnRequestSettingResponse from(ReturnRequestSetting value) {
        return new ReturnRequestSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getReason(), value.getReference(), value.getAttempts(), value.getItemId());
    }
}
