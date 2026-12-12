package com.example.catalog.order

import com.example.catalog.common.time.DateTimeUtils

data class OrderResponse(
    val id: Long,
    val itemId: Long,
    val quantity: Int,
    val amountWon: Long,
    val createdAt: String,
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = order.id!!,
            itemId = order.itemId,
            quantity = order.quantity,
            amountWon = order.amountWon,
            createdAt = DateTimeUtils.formatForZone(order.createdAt, DateTimeUtils.zoneOrUtc(order.customerZone)),
        )
    }
}
