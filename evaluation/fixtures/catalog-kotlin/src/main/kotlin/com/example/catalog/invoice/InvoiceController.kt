package com.example.catalog.invoice

import com.example.catalog.common.money.MoneyFormatter
import com.example.catalog.order.OrderRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
class InvoiceController(private val orderRepository: OrderRepository) {

    @GetMapping("/invoices/{orderId}")
    fun get(@PathVariable orderId: Long): Map<String, Any> {
        val order = orderRepository.findById(orderId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Order $orderId not found") }
        return mapOf("orderId" to orderId, "amount" to MoneyFormatter.format(order.amountWon))
    }
}
