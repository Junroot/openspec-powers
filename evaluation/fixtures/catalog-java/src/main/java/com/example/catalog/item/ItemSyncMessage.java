package com.example.catalog.item;

public record ItemSyncMessage(long itemId, String name, long priceCents) {
}
