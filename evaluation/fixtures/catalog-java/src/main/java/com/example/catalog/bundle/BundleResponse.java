package com.example.catalog.bundle;

import java.time.Instant;

public record BundleResponse(long id, String status, Instant createdAt, long points, int quantity, int priority, String reference, String source) {

    static BundleResponse from(Bundle value) {
        return new BundleResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getQuantity(), value.getPriority(), value.getReference(), value.getSource());
    }
}
