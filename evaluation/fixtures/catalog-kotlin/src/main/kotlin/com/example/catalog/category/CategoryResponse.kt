package com.example.catalog.category

data class CategoryResponse(val id: Long, val name: String, val parentId: Long?) {
    companion object {
        fun from(category: Category) = CategoryResponse(category.id!!, category.name, category.parentId)
    }
}
