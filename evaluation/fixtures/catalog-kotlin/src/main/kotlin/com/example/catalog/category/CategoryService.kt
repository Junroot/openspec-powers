package com.example.catalog.category

import com.example.catalog.common.web.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoryService(private val categoryRepository: CategoryRepository) {

    @Transactional
    fun create(request: CategoryRequest): CategoryResponse {
        val parentId = request.parentId
        if (parentId != null && !categoryRepository.existsById(parentId)) {
            throw NotFoundException("Category", parentId)
        }
        return CategoryResponse.from(categoryRepository.save(Category(request.name, parentId)))
    }

    @Transactional(readOnly = true)
    fun roots(): List<CategoryResponse> = categoryRepository.findByParentId(null).map(CategoryResponse::from)

    @Transactional(readOnly = true)
    fun children(parentId: Long): List<CategoryResponse> =
        categoryRepository.findByParentId(parentId).map(CategoryResponse::from)
}
