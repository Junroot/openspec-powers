package com.example.catalog.question.history;

public record ProductQuestionEventRequest(String title, int quantity, int priority, String source, Long itemId) {
}
