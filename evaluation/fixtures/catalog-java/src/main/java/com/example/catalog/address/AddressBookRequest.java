package com.example.catalog.address;

public record AddressBookRequest(String note, int quantity, String label, int priority, long weightGrams) {
}
