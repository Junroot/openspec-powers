package com.example.catalog.item

import org.springframework.data.jpa.repository.JpaRepository

interface ItemRepository : JpaRepository<Item, Long> {
    fun findByCategoryId(categoryId: Long): List<Item>
}
