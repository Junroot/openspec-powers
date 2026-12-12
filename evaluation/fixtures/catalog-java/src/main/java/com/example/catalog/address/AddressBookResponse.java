package com.example.catalog.address;

import java.time.Instant;

public record AddressBookResponse(long id, String status, Instant createdAt, String note, int quantity, String label, int priority, long weightGrams) {

    static AddressBookResponse from(AddressBook value) {
        return new AddressBookResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getQuantity(), value.getLabel(), value.getPriority(), value.getWeightGrams());
    }
}
