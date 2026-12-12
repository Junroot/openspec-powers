package com.example.catalog.subscription;

public record SubscriptionRequest(int rating, int priority, String reason, String reference) {
}
