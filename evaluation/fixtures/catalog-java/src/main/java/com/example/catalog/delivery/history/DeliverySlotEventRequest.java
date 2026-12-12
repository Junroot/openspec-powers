package com.example.catalog.delivery.history;

public record DeliverySlotEventRequest(String title, int rating, int quantity, String label, String source, Long itemId) {
}
