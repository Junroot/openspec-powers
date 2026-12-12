package com.example.catalog.pricing

data class QuoteResponse(
    val itemId: Long,
    val quantity: Int,
    val unitPriceWon: Long,
    val discountPercent: Int,
    val totalWon: Long,
)
