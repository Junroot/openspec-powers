package com.example.catalog.order

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/orders")
class OrderController(private val orderService: OrderService) {

    @PostMapping
    fun place(@RequestBody request: OrderRequest): OrderResponse = orderService.place(request)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): OrderResponse = orderService.get(id)
}
