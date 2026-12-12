package com.example.catalog.review;

import java.time.Instant;

public record ReviewResponse(long id, String status, Instant createdAt, String note, int priority, String reason) {

    static ReviewResponse from(Review value) {
        return new ReviewResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getPriority(), value.getReason());
    }
}
