package com.example.catalog.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ShelfPriceCalculatorTest {

    @Autowired
    ShelfPriceCalculator calculator;

    @Autowired
    CategoryRepository categoryRepository;

    @Test
    void noCategoryMeansListPrice() {
        assertThat(calculator.salePriceCents(1000, null)).isEqualTo(1000);
    }

    @Test
    void discountIsAppliedWithIntegerArithmetic() {
        Category category = new Category("Clearance", null);
        category.changeDiscount(15);
        long categoryId = categoryRepository.save(category).getId();

        assertThat(calculator.salePriceCents(999, categoryId)).isEqualTo(850);
    }

    @Test
    void unknownCategoryMeansNoDiscount() {
        assertThat(calculator.salePriceCents(1000, 987654L)).isEqualTo(1000);
    }
}
