package com.example.catalog.localization.history;

import java.time.Instant;

public record TranslationEventResponse(long id, String status, Instant createdAt, String note, String reference, String source, long weightGrams, Long itemId) {

    static TranslationEventResponse from(TranslationEvent value) {
        return new TranslationEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getReference(), value.getSource(), value.getWeightGrams(), value.getItemId());
    }
}
