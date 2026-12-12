package com.example.catalog.consent;

public record ConsentRequest(String region, Long customerId, String source, long weightGrams, Long itemId) {
}
