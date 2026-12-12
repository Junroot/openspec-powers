package com.example.catalog.compare.history;

public record ComparisonEventRequest(String channel, String reason, long amountCents, Long itemId) {
}
