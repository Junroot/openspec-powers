package com.example.catalog.question;

import java.time.Instant;

public record ProductQuestionResponse(long id, String status, Instant createdAt, String note, int rating, int quantity, boolean active, String reference, Long itemId) {

    static ProductQuestionResponse from(ProductQuestion value) {
        return new ProductQuestionResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getNote(), value.getRating(), value.getQuantity(), value.isActive(), value.getReference(), value.getItemId());
    }
}
