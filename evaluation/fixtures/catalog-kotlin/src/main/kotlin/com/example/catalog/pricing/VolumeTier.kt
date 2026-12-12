package com.example.catalog.pricing

enum class VolumeTier(val minQuantity: Int, val discountPercent: Int) {
    BULK(100, 10),
    TRADE(10, 5),
    RETAIL(1, 0);

    companion object {
        fun forQuantity(quantity: Int): VolumeTier = entries.first { quantity >= it.minQuantity }
    }
}
