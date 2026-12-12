package com.example.catalog.media.history;

import java.time.Instant;

public record MediaAssetEventResponse(long id, String status, Instant createdAt, int quantity, int priority, String reference, Long itemId) {

    static MediaAssetEventResponse from(MediaAssetEvent value) {
        return new MediaAssetEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getPriority(), value.getReference(), value.getItemId());
    }
}
