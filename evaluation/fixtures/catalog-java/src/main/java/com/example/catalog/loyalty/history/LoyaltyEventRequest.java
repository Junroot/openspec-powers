package com.example.catalog.loyalty.history;

public record LoyaltyEventRequest(String title, String note, String reference, Long itemId) {
}
