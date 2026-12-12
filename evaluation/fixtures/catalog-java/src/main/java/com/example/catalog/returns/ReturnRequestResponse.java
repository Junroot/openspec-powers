package com.example.catalog.returns;

import java.time.Instant;

public record ReturnRequestResponse(long id, String status, Instant createdAt, String channel, Long customerId, String reference) {

    static ReturnRequestResponse from(ReturnRequest value) {
        return new ReturnRequestResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getChannel(), value.getCustomerId(), value.getReference());
    }
}
