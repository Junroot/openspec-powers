package com.example.catalog.cart;

public record CartRequest(String title, int rating, long amountCents, String reference, long weightGrams) {
}
