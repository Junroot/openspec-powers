package com.example.catalog.pricing;

import com.example.catalog.category.CategoryService;
import org.springframework.stereotype.Component;

@Component
public class ShelfPriceCalculator {

    private final CategoryService categoryService;

    public ShelfPriceCalculator(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public long salePriceCents(long listPriceCents, Long categoryId) {
        int percent = categoryService.discountPercent(categoryId);
        return listPriceCents - listPriceCents * percent / 100;
    }
}
