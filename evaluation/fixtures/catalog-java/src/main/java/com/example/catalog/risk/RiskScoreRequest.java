package com.example.catalog.risk;

public record RiskScoreRequest(String title, int quantity, String reason, int attempts, long weightGrams) {
}
