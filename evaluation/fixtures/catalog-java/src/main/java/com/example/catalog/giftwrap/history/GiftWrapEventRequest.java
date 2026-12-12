package com.example.catalog.giftwrap.history;

public record GiftWrapEventRequest(String note, int priority, Long customerId, int attempts, long weightGrams, Long itemId) {
}
