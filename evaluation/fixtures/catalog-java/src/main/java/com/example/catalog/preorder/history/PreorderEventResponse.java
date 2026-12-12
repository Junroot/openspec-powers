package com.example.catalog.preorder.history;

import java.time.Instant;

public record PreorderEventResponse(long id, String status, Instant createdAt, String note, Long customerId, int attempts) {

    static PreorderEventResponse from(PreorderEvent value) {
        return new PreorderEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getCustomerId(), value.getAttempts());
    }
}
