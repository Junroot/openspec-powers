package com.example.catalog.address.history;

import java.time.Instant;

public record AddressBookEventResponse(long id, String status, Instant createdAt, String label, int priority, int attempts, String source) {

    static AddressBookEventResponse from(AddressBookEvent value) {
        return new AddressBookEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getLabel(), value.getPriority(), value.getAttempts(), value.getSource());
    }
}
