package com.example.catalog.pickup.history;

public record PickupPointEventRequest(int priority, boolean active, int attempts) {
}
