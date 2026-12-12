package com.example.catalog.admin

import com.example.catalog.order.OrderRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class AdminStatusController(private val orderRepository: OrderRepository) {

    @GetMapping("/admin/status")
    fun status() = StatusResponse("UP", orderRepository.count())
}
