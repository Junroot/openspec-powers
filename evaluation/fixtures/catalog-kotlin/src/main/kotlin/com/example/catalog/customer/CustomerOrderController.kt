package com.example.catalog.customer

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CustomerOrderController(private val customerOrderService: CustomerOrderService) {

    @PutMapping("/customers/{customerId}/orders/{orderId}")
    fun attach(@PathVariable customerId: Long, @PathVariable orderId: Long): CustomerOrderResponse =
        customerOrderService.attach(customerId, orderId)
}
