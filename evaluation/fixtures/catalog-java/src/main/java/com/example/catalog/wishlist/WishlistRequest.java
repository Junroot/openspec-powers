package com.example.catalog.wishlist;

public record WishlistRequest(String channel, int priority, Long customerId, String locale) {
}
