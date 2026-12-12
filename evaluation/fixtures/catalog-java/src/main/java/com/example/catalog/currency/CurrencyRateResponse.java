package com.example.catalog.currency;

import java.time.Instant;

public record CurrencyRateResponse(long id, String status, Instant createdAt, int quantity, int priority, String locale, Long itemId) {

    static CurrencyRateResponse from(CurrencyRate value) {
        return new CurrencyRateResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getPriority(), value.getLocale(), value.getItemId());
    }
}
