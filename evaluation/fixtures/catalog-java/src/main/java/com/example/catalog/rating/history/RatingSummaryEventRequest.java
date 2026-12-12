package com.example.catalog.rating.history;

public record RatingSummaryEventRequest(String note, int rating, int quantity, Long customerId, boolean active) {
}
