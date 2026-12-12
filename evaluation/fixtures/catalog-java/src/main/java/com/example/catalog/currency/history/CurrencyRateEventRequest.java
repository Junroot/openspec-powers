package com.example.catalog.currency.history;

public record CurrencyRateEventRequest(String note, int quantity, String reason, int attempts, String source) {
}
