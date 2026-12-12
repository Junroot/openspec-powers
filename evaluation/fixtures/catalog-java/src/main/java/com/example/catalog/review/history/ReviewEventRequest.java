package com.example.catalog.review.history;

public record ReviewEventRequest(int rating, String channel, long amountCents, Long customerId, long weightGrams) {
}
