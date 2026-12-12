package com.example.catalog.checkout.settings;

import java.time.Instant;

public record CheckoutSettingResponse(long id, String status, Instant createdAt, String region, String locale, String reference, int attempts) {

    static CheckoutSettingResponse from(CheckoutSetting value) {
        return new CheckoutSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRegion(), value.getLocale(), value.getReference(), value.getAttempts());
    }
}
