package com.example.catalog.order

import java.time.Instant

data class OrderResponse(
    val id: Long,
    val itemId: Long,
    val quantity: Int,
    val amountWon: Long,
    val createdAt: Instant,
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = order.id!!,
            itemId = order.itemId,
            quantity = order.quantity,
            amountWon = order.amountWon,
            createdAt = order.createdAt,
        )
    }
}
