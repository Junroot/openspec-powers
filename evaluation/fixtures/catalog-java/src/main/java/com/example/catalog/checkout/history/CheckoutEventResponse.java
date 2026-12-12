package com.example.catalog.checkout.history;

import java.time.Instant;

public record CheckoutEventResponse(long id, String status, Instant createdAt, String title, int rating, long points, int priority, String reference) {

    static CheckoutEventResponse from(CheckoutEvent value) {
        return new CheckoutEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRating(), value.getPoints(), value.getPriority(), value.getReference());
    }
}
