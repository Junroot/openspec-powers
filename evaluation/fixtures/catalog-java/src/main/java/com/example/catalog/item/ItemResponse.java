package com.example.catalog.item;

import java.time.Instant;

public record ItemResponse(long id, String name, long priceCents, Instant updatedAt) {

    static ItemResponse from(Item item, long shownPriceCents) {
        return new ItemResponse(item.getId(), item.getName(), shownPriceCents, item.getUpdatedAt());
    }
}
