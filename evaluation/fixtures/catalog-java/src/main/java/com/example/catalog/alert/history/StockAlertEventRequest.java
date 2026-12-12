package com.example.catalog.alert.history;

public record StockAlertEventRequest(String note, String region, String reference, int attempts, String source) {
}
