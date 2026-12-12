package com.example.catalog.giftcard.history;

public record GiftCardEventRequest(long amountCents, String source, long weightGrams, Long itemId) {
}
