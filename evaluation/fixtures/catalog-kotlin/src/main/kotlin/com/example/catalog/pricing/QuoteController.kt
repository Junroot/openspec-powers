package com.example.catalog.pricing

import com.example.catalog.common.web.NotFoundException
import com.example.catalog.item.ItemRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class QuoteController(
    private val itemRepository: ItemRepository,
    private val quoteCalculator: QuoteCalculator,
) {

    @GetMapping("/quotes")
    fun quote(@RequestParam itemId: Long, @RequestParam quantity: Int): QuoteResponse {
        require(quantity > 0) { "Quantity must be positive" }
        val item = itemRepository.findById(itemId).orElseThrow { NotFoundException("Item", itemId) }
        val tier = VolumeTier.forQuantity(quantity)
        return QuoteResponse(
            itemId = itemId,
            quantity = quantity,
            unitPriceWon = item.priceWon,
            discountPercent = tier.discountPercent,
            totalWon = quoteCalculator.totalWon(item.priceWon, quantity, tier),
        )
    }
}
