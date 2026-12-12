package com.example.catalog.delivery;

public record DeliverySlotRequest(int quantity, String channel, long weightGrams) {
}
