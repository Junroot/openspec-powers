package com.example.catalog.order

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/orders")
class OrderController(private val orderRepository: OrderRepository) {

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): OrderResponse =
        orderRepository.findById(id)
            .map(OrderResponse::from)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Order $id not found") }
}
