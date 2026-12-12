package com.example.catalog.pricing;

import org.springframework.stereotype.Component;

@Component
public class QuoteCalculator {

    public QuoteResponse quote(long unitPriceCents, int quantity) {
        if (unitPriceCents < 0 || quantity < 1) {
            throw new IllegalArgumentException("Unit price must not be negative and quantity must be at least 1");
        }
        int discount = VolumeTier.forQuantity(quantity).discountPercent();
        long gross = unitPriceCents * quantity;
        long total = gross - gross * discount / 100;
        return new QuoteResponse(unitPriceCents, quantity, discount, total);
    }
}
