package com.example.catalog.localization.history;

public record TranslationEventRequest(String note, String reference, String source, long weightGrams, Long itemId) {
}
