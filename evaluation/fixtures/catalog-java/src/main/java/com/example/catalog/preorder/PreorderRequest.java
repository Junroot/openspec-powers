package com.example.catalog.preorder;

public record PreorderRequest(String label, String reason, int attempts, String source) {
}
