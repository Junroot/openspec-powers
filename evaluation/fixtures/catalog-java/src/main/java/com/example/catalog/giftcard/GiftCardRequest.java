package com.example.catalog.giftcard;

public record GiftCardRequest(String title, long points, int quantity, int attempts, Long itemId) {
}
