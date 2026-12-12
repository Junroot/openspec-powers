package com.example.catalog.pricing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuoteController {

    private final QuoteCalculator quoteCalculator;

    public QuoteController(QuoteCalculator quoteCalculator) {
        this.quoteCalculator = quoteCalculator;
    }

    @GetMapping("/pricing/quote")
    public QuoteResponse quote(@RequestParam long unitPriceCents, @RequestParam int quantity) {
        return quoteCalculator.quote(unitPriceCents, quantity);
    }
}
