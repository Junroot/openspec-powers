package com.example.catalog.faq.history;

import java.time.Instant;

public record FaqEntryEventResponse(long id, String status, Instant createdAt, String note, int rating, long points, String region) {

    static FaqEntryEventResponse from(FaqEntryEvent value) {
        return new FaqEntryEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getRating(), value.getPoints(), value.getRegion());
    }
}
