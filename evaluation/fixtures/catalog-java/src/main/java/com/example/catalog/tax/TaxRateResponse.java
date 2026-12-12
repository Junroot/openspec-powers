package com.example.catalog.tax;

import java.time.Instant;

public record TaxRateResponse(long id, String status, Instant createdAt, int rating, long amountCents, boolean active, int attempts, long weightGrams) {

    static TaxRateResponse from(TaxRate value) {
        return new TaxRateResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getAmountCents(), value.isActive(), value.getAttempts(), value.getWeightGrams());
    }
}
