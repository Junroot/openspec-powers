package com.example.catalog.catalog

import com.example.catalog.category.CategoryRepository
import com.example.catalog.item.ItemRepository
import com.example.catalog.supplier.SupplierRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CatalogStatsController(
    private val itemRepository: ItemRepository,
    private val categoryRepository: CategoryRepository,
    private val supplierRepository: SupplierRepository,
) {

    @GetMapping("/catalog/stats")
    fun stats() = CatalogStatsResponse(
        items = itemRepository.count(),
        categories = categoryRepository.count(),
        suppliers = supplierRepository.count(),
    )
}
