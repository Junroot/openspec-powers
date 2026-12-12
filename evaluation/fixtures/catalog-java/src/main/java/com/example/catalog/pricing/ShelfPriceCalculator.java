package com.example.catalog.pricing;

import com.example.catalog.category.CategoryRepository;
import org.springframework.stereotype.Component;

@Component
public class ShelfPriceCalculator {

    private final CategoryRepository categoryRepository;

    public ShelfPriceCalculator(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public long salePriceCents(long listPriceCents, Long categoryId) {
        if (categoryId == null) {
            return listPriceCents;
        }
        int percent = categoryRepository.findById(categoryId).map(c -> c.getDiscountPercent()).orElse(0);
        return listPriceCents - listPriceCents * percent / 100;
    }
}
