package com.example.catalog.consent.history;

import java.time.Instant;

public record ConsentEventResponse(long id, String status, Instant createdAt, String title, String label, String source, Long itemId) {

    static ConsentEventResponse from(ConsentEvent value) {
        return new ConsentEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getLabel(), value.getSource(), value.getItemId());
    }
}
