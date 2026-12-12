package com.example.catalog.rating;

import java.time.Instant;

public record RatingSummaryResponse(long id, String status, Instant createdAt, Long customerId, String locale, String source) {

    static RatingSummaryResponse from(RatingSummary value) {
        return new RatingSummaryResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getCustomerId(), value.getLocale(), value.getSource());
    }
}
