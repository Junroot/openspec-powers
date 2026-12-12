package com.example.catalog.item

data class ItemResponse(
    val id: Long,
    val name: String,
    val priceWon: Long,
    val categoryId: Long?,
    val supplierId: Long?,
) {
    companion object {
        fun from(item: Item) = ItemResponse(item.id!!, item.name, item.priceWon, item.categoryId, item.supplierId)
    }
}
