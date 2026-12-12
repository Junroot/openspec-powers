package com.example.catalog.marketplace.settings;

import java.time.Instant;

public record ListingSettingResponse(long id, String status, Instant createdAt, String note, String channel, String region, int attempts, Long itemId) {

    static ListingSettingResponse from(ListingSetting value) {
        return new ListingSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getChannel(), value.getRegion(), value.getAttempts(), value.getItemId());
    }
}
