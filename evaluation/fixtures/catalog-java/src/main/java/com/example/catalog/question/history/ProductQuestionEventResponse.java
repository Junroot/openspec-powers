package com.example.catalog.question.history;

import java.time.Instant;

public record ProductQuestionEventResponse(long id, String status, Instant createdAt, String title, int quantity, int priority, String source, Long itemId) {

    static ProductQuestionEventResponse from(ProductQuestionEvent value) {
        return new ProductQuestionEventResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getTitle(), value.getQuantity(), value.getPriority(), value.getSource(), value.getItemId());
    }
}
