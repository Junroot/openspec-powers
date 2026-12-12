package com.example.catalog.payment.history;

import java.time.Instant;

public record PaymentEventResponse(long id, String status, Instant createdAt, String title, String region, Long customerId) {

    static PaymentEventResponse from(PaymentEvent value) {
        return new PaymentEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getRegion(), value.getCustomerId());
    }
}
