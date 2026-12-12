package com.example.catalog.label;

public record PrintLabelRequest(String label, boolean active, int attempts, String source) {
}
