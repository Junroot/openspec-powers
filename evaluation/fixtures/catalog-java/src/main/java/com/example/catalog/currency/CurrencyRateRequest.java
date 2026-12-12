package com.example.catalog.currency;

public record CurrencyRateRequest(int quantity, int priority, String locale, Long itemId) {
}
