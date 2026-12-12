package com.example.catalog.returns.history;

public record ReturnRequestEventRequest(long points, String label, int priority, boolean active, String source) {
}
