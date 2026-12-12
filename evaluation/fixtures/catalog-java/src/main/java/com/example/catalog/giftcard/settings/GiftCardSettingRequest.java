package com.example.catalog.giftcard.settings;

public record GiftCardSettingRequest(long points, int quantity, String label, long amountCents, boolean active, Long itemId) {
}
