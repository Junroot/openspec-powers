package com.example.catalog.checkout.history;

public record CheckoutEventRequest(String title, int rating, long points, int priority, String reference) {
}
