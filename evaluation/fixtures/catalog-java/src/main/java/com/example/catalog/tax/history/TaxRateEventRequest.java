package com.example.catalog.tax.history;

public record TaxRateEventRequest(String note, String reason, boolean active, String reference, Long itemId) {
}
