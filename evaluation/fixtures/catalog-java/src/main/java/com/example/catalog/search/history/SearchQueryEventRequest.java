package com.example.catalog.search.history;

public record SearchQueryEventRequest(int rating, String label, String channel, long amountCents, boolean active, Long itemId) {
}
