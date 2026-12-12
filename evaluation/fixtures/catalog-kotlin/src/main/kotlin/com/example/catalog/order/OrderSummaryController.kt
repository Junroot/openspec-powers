package com.example.catalog.order

import com.example.catalog.common.money.MoneyFormatter
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
class OrderSummaryController(private val orderRepository: OrderRepository) {

    @GetMapping("/orders/{id}/summary")
    fun summary(@PathVariable id: Long): Map<String, Any> {
        val order = orderRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Order $id not found") }
        return mapOf("id" to order.id!!, "total" to MoneyFormatter.format(order.amountWon))
    }
}
