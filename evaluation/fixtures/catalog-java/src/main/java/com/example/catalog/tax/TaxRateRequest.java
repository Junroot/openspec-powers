package com.example.catalog.tax;

public record TaxRateRequest(int rating, long amountCents, boolean active, int attempts, long weightGrams) {
}
