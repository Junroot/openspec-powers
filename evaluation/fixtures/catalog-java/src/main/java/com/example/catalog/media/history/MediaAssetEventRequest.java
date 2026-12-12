package com.example.catalog.media.history;

public record MediaAssetEventRequest(int quantity, int priority, String reference, Long itemId) {
}
