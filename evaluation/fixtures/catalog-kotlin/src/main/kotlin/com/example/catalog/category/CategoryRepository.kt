package com.example.catalog.category

import org.springframework.data.jpa.repository.JpaRepository

interface CategoryRepository : JpaRepository<Category, Long> {
    fun findByParentId(parentId: Long?): List<Category>
}
