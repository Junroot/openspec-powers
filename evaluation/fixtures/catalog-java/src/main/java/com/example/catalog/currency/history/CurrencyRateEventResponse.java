package com.example.catalog.currency.history;

import java.time.Instant;

public record CurrencyRateEventResponse(long id, String status, Instant createdAt, String note, int quantity, String reason, int attempts, String source) {

    static CurrencyRateEventResponse from(CurrencyRateEvent value) {
        return new CurrencyRateEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getReason(), value.getAttempts(), value.getSource());
    }
}
