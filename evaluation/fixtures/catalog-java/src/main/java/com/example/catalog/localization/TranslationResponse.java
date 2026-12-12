package com.example.catalog.localization;

import java.time.Instant;

public record TranslationResponse(long id, String status, Instant createdAt, int quantity, String label, int priority, long amountCents, boolean active, Long itemId) {

    static TranslationResponse from(Translation value) {
        return new TranslationResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getQuantity(), value.getLabel(), value.getPriority(), value.getAmountCents(), value.isActive(), value.getItemId());
    }
}
