package com.example.catalog.media;

import java.time.Instant;

public record MediaAssetResponse(long id, String status, Instant createdAt, String note, String channel, String reason, String reference, Long itemId) {

    static MediaAssetResponse from(MediaAsset value) {
        return new MediaAssetResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getChannel(), value.getReason(), value.getReference(), value.getItemId());
    }
}
