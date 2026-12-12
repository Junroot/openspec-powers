package com.example.catalog.localization;

public record TranslationRequest(int quantity, String label, int priority, long amountCents, boolean active, Long itemId) {
}
