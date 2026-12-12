package com.example.catalog.item

data class ItemRequest(
    val name: String,
    val priceWon: Long,
    val categoryId: Long? = null,
    val supplierId: Long? = null,
)
