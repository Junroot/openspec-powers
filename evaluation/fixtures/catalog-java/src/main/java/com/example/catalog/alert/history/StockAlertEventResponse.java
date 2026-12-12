package com.example.catalog.alert.history;

import java.time.Instant;

public record StockAlertEventResponse(long id, String status, Instant createdAt, String note, String region, String reference, int attempts, String source) {

    static StockAlertEventResponse from(StockAlertEvent value) {
        return new StockAlertEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getRegion(), value.getReference(), value.getAttempts(), value.getSource());
    }
}
