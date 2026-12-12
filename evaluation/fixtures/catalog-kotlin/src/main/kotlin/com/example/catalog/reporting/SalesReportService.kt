package com.example.catalog.reporting

import com.example.catalog.order.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SalesReportService(private val orderRepository: OrderRepository) {

    @Transactional(readOnly = true)
    fun salesByItem(): List<SalesLine> =
        orderRepository.findAll()
            .groupBy { it.itemId }
            .map { (itemId, orders) -> SalesLine(itemId, orders.sumOf { it.quantity.toLong() }, orders.sumOf { it.amountWon }) }
            .sortedByDescending { it.revenueWon }
}
