package com.example.catalog.tax.settings;

import java.time.Instant;

public record TaxRateSettingResponse(long id, String status, Instant createdAt, String title, long amountCents, String reference) {

    static TaxRateSettingResponse from(TaxRateSetting value) {
        return new TaxRateSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getAmountCents(), value.getReference());
    }
}
