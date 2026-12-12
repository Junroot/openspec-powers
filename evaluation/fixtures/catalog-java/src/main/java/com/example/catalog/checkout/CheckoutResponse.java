package com.example.catalog.checkout;

import java.time.Instant;

public record CheckoutResponse(long id, String status, Instant createdAt, String region, Long customerId, String locale) {

    static CheckoutResponse from(Checkout value) {
        return new CheckoutResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getRegion(), value.getCustomerId(), value.getLocale());
    }
}
