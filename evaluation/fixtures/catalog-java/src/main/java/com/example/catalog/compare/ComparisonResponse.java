package com.example.catalog.compare;

import java.time.Instant;

public record ComparisonResponse(long id, String status, Instant createdAt, int rating, String reason, boolean active, String locale) {

    static ComparisonResponse from(Comparison value) {
        return new ComparisonResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getReason(), value.isActive(), value.getLocale());
    }
}
