package com.example.catalog.storefront.history;

public record StorefrontEventRequest(String channel, String region, int attempts) {
}
