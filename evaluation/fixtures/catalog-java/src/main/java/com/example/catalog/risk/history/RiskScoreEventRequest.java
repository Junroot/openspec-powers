package com.example.catalog.risk.history;

public record RiskScoreEventRequest(long points, int quantity, String label, boolean active) {
}
