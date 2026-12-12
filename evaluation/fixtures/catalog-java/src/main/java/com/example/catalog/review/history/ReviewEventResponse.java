package com.example.catalog.review.history;

import java.time.Instant;

public record ReviewEventResponse(long id, String status, Instant createdAt, int rating, String channel, long amountCents, Long customerId, long weightGrams) {

    static ReviewEventResponse from(ReviewEvent value) {
        return new ReviewEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getChannel(), value.getAmountCents(), value.getCustomerId(), value.getWeightGrams());
    }
}
