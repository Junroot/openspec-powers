package com.example.catalog.checkout;

public record CheckoutRequest(String region, Long customerId, String locale) {
}
