package com.example.catalog.wishlist;

import java.time.Instant;

public record WishlistResponse(long id, String status, Instant createdAt, String channel, int priority, Long customerId, String locale) {

    static WishlistResponse from(Wishlist value) {
        return new WishlistResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getPriority(), value.getCustomerId(), value.getLocale());
    }
}
