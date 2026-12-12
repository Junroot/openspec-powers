package com.example.catalog.wishlist.settings;

import java.time.Instant;

public record WishlistSettingResponse(long id, String status, Instant createdAt, int priority, String reason, String reference, String source, long weightGrams) {

    static WishlistSettingResponse from(WishlistSetting value) {
        return new WishlistSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPriority(), value.getReason(), value.getReference(), value.getSource(), value.getWeightGrams());
    }
}
