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
}
