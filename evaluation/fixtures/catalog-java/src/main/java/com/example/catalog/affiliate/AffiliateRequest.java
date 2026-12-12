package com.example.catalog.affiliate;

public record AffiliateRequest(int rating, String reason, boolean active, String locale, int attempts, Long itemId) {
}
