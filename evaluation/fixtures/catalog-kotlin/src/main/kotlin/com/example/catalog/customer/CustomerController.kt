package com.example.catalog.customer

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/customers")
class CustomerController(private val customerService: CustomerService) {

    @PostMapping
    fun create(@RequestBody request: CustomerRequest): CustomerResponse = customerService.create(request)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): CustomerResponse = customerService.get(id)
}
