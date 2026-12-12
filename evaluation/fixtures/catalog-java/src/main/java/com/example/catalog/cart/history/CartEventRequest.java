package com.example.catalog.cart.history;

public record CartEventRequest(int quantity, String channel, int priority, int attempts) {
}
