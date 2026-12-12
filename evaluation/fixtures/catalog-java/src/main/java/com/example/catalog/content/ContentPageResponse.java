package com.example.catalog.content;

import java.time.Instant;

public record ContentPageResponse(long id, String status, Instant createdAt, int quantity, String label, String reference) {

    static ContentPageResponse from(ContentPage value) {
        return new ContentPageResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getLabel(), value.getReference());
    }
}
