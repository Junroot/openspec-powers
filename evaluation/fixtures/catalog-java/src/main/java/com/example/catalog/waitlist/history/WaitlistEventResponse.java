package com.example.catalog.waitlist.history;

import java.time.Instant;

public record WaitlistEventResponse(long id, String status, Instant createdAt, int quantity, Long customerId, String locale, String reference) {

    static WaitlistEventResponse from(WaitlistEvent value) {
        return new WaitlistEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getCustomerId(), value.getLocale(), value.getReference());
    }
}
