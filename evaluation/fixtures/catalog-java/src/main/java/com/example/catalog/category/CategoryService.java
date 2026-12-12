package com.example.catalog.category;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (request.parentId() != null && !categoryRepository.existsById(request.parentId())) {
            throw new NotFoundException("Category", request.parentId());
        }
        return CategoryResponse.from(categoryRepository.save(new Category(request.name(), request.parentId())));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> children(long parentId) {
        return categoryRepository.findByParentId(parentId).stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> roots() {
        return categoryRepository.findByParentId(null).stream().map(CategoryResponse::from).toList();
    }

    @Transactional
    public CategoryResponse setDiscount(long id, Integer percent) {
        if (percent == null || percent < 0 || percent > 90) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 90");
        }
        Category category = categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
        category.changeDiscount(percent);
        return CategoryResponse.from(category);
    }

    @Transactional(readOnly = true)
    public int discountPercent(Long categoryId) {
        if (categoryId == null) {
            return 0;
        }
        return categoryRepository.findById(categoryId).map(c -> c.getDiscountPercent()).orElse(0);
    }
}
