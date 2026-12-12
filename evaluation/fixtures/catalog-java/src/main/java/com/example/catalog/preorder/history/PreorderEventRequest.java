package com.example.catalog.preorder.history;

public record PreorderEventRequest(String note, Long customerId, int attempts) {
}
