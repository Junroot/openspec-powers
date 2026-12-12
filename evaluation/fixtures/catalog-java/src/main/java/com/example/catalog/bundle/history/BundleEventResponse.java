package com.example.catalog.bundle.history;

import java.time.Instant;

public record BundleEventResponse(long id, String status, Instant createdAt, String note, int rating, String label, String region) {

    static BundleEventResponse from(BundleEvent value) {
        return new BundleEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getRating(), value.getLabel(), value.getRegion());
    }
}
