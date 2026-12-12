package com.example.catalog.currency.settings;

import java.time.Instant;

public record CurrencyRateSettingResponse(long id, String status, Instant createdAt, int rating, int priority, Long customerId, boolean active) {

    static CurrencyRateSettingResponse from(CurrencyRateSetting value) {
        return new CurrencyRateSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getPriority(), value.getCustomerId(), value.isActive());
    }
}
