package com.example.catalog.invoicing

import com.example.catalog.common.money.MoneyFormatter
import com.example.catalog.common.web.NotFoundException
import com.example.catalog.order.OrderRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class InvoiceController(private val orderRepository: OrderRepository) {

    @GetMapping("/invoices/{orderId}")
    fun invoice(@PathVariable orderId: Long): InvoiceResponse {
        val order = orderRepository.findById(orderId)
            .orElseThrow { NotFoundException("Order", orderId) }
        return InvoiceResponse(orderId, MoneyFormatter.format(order.amountWon))
    }
}
