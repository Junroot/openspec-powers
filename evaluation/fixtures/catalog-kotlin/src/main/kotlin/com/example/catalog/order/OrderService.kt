package com.example.catalog.order

import com.example.catalog.common.web.NotFoundException
import com.example.catalog.item.ItemRepository
import java.time.Duration
import java.time.Instant
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val itemRepository: ItemRepository,
) {

    @Transactional
    fun place(request: OrderRequest): OrderResponse {
        require(request.quantity > 0) { "Quantity must be positive" }
        val item = itemRepository.findById(request.itemId)
            .orElseThrow { NotFoundException("Item", request.itemId) }
        val now = Instant.now()
        val order = Order(
            itemId = item.id!!,
            quantity = request.quantity,
            amountWon = item.priceWon * request.quantity,
            createdAt = now,
            dueAt = now.plus(DUE_AFTER),
            customerZone = request.customerZone,
        )
        return OrderResponse.from(orderRepository.save(order))
    }

    @Transactional(readOnly = true)
    fun get(id: Long): OrderResponse =
        orderRepository.findById(id)
            .map(OrderResponse::from)
            .orElseThrow { NotFoundException("Order", id) }

    private companion object {
        val DUE_AFTER: Duration = Duration.ofDays(14)
    }
}
