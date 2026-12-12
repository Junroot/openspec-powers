package com.example.catalog.loyalty.settings;

import java.time.Instant;

public record LoyaltySettingResponse(long id, String status, Instant createdAt, long points, String reason, String locale, String reference, long weightGrams) {

    static LoyaltySettingResponse from(LoyaltySetting value) {
        return new LoyaltySettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getReason(), value.getLocale(), value.getReference(), value.getWeightGrams());
    }
}
