package com.example.catalog.faq;

import java.time.Instant;

public record FaqEntryResponse(long id, String status, Instant createdAt, int rating, long points, long amountCents, int attempts, long weightGrams) {

    static FaqEntryResponse from(FaqEntry value) {
        return new FaqEntryResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRating(), value.getPoints(), value.getAmountCents(), value.getAttempts(), value.getWeightGrams());
    }
}
