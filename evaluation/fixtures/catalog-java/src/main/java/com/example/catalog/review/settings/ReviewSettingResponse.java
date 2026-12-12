package com.example.catalog.review.settings;

import java.time.Instant;

public record ReviewSettingResponse(long id, String status, Instant createdAt, int rating, int quantity, long amountCents, String locale) {

    static ReviewSettingResponse from(ReviewSetting value) {
        return new ReviewSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getQuantity(), value.getAmountCents(), value.getLocale());
    }
}
