package com.example.catalog.wishlist.settings;

public record WishlistSettingRequest(int priority, String reason, String reference, String source, long weightGrams) {
}
