package com.example.catalog.item;

import com.example.catalog.common.time.DateTimeUtils;
import java.time.ZoneOffset;

public record ItemResponse(long id, String name, long priceCents, String updatedAt) {

    static ItemResponse from(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getPriceCents(),
                DateTimeUtils.formatForZone(item.getUpdatedAt(), ZoneOffset.UTC));
    }
}
