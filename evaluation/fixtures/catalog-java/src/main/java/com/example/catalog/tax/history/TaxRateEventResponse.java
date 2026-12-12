package com.example.catalog.tax.history;

import java.time.Instant;

public record TaxRateEventResponse(long id, String status, Instant createdAt, String note, String reason, boolean active, String reference, Long itemId) {

    static TaxRateEventResponse from(TaxRateEvent value) {
        return new TaxRateEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReason(), value.isActive(), value.getReference(), value.getItemId());
    }
}
