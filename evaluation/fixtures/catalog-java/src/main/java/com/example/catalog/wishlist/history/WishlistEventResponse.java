package com.example.catalog.wishlist.history;

import java.time.Instant;

public record WishlistEventResponse(long id, String status, Instant createdAt, String title, String channel, String reason) {

    static WishlistEventResponse from(WishlistEvent value) {
        return new WishlistEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getChannel(), value.getReason());
    }
}
