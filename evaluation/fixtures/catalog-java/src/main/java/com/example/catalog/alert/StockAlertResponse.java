package com.example.catalog.alert;

import java.time.Instant;

public record StockAlertResponse(long id, String status, Instant createdAt, int rating, long points, String source) {

    static StockAlertResponse from(StockAlert value) {
        return new StockAlertResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getPoints(), value.getSource());
    }
}
