package com.example.catalog.marketplace;

public record ListingRequest(String title, Long customerId, int attempts, Long itemId) {
}
