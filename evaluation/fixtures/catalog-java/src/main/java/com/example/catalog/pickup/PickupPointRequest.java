package com.example.catalog.pickup;

public record PickupPointRequest(Long customerId, boolean active, String locale, long weightGrams, Long itemId) {
}
