package com.example.catalog.order

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderSummaryService(private val orderRepository: OrderRepository) {

    @Transactional(readOnly = true)
    fun summarize(): OrderSummary {
        val orders = orderRepository.findAll()
        return OrderSummary(orders.size.toLong(), orders.sumOf { it.amountWon })
    }
}
