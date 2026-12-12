package com.example.catalog.pricing

import org.springframework.stereotype.Component

@Component
class QuoteCalculator {

    fun totalWon(unitPriceWon: Long, quantity: Int, tier: VolumeTier): Long =
        unitPriceWon * quantity * (100 - tier.discountPercent) / 100
}
