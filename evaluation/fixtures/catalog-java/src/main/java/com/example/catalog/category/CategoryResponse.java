package com.example.catalog.category;

public record CategoryResponse(long id, String name, Long parentId, int discountPercent) {

    static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getParentId(),
                category.getDiscountPercent());
    }
}
