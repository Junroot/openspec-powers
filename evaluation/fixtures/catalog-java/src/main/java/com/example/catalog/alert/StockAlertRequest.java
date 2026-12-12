package com.example.catalog.alert;

public record StockAlertRequest(int rating, long points, String source) {
}
