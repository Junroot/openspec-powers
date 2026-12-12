package com.example.catalog.item

import com.example.catalog.common.web.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemService(private val itemRepository: ItemRepository) {

    @Transactional
    fun create(request: ItemRequest): ItemResponse {
        require(request.priceWon >= 0) { "Price must not be negative" }
        val item = Item(request.name, request.priceWon, request.categoryId, request.supplierId)
        return ItemResponse.from(itemRepository.save(item))
    }

    @Transactional(readOnly = true)
    fun get(id: Long): ItemResponse =
        itemRepository.findById(id)
            .map(ItemResponse::from)
            .orElseThrow { NotFoundException("Item", id) }

    @Transactional(readOnly = true)
    fun inCategory(categoryId: Long): List<ItemResponse> =
        itemRepository.findByCategoryId(categoryId).map(ItemResponse::from)
}
