package com.example.catalog.address.history;

public record AddressBookEventRequest(String label, int priority, int attempts, String source) {
}
