package com.example.catalog.question;

public record ProductQuestionRequest(String note, int rating, int quantity, boolean active, String reference, Long itemId) {
}
