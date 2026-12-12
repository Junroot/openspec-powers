package com.example.catalog.giftcard.settings;

import java.time.Instant;

public record GiftCardSettingResponse(long id, String status, Instant createdAt, long points, int quantity, String label, long amountCents, boolean active, Long itemId) {

    static GiftCardSettingResponse from(GiftCardSetting value) {
        return new GiftCardSettingResponse(value.getId(), value.getStatus(), value.getCreatedAt(), value.getPoints(), value.getQuantity(), value.getLabel(), value.getAmountCents(), value.isActive(), value.getItemId());
    }
}
