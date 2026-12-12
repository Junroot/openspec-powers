package com.example.catalog.storefront;

public record StorefrontRequest(String title, String region, Long customerId, boolean active) {
}
