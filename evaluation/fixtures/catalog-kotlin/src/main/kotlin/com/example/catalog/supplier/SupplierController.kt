package com.example.catalog.supplier

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/suppliers")
class SupplierController(private val supplierService: SupplierService) {

    @PostMapping
    fun create(@RequestBody request: SupplierRequest): SupplierResponse = supplierService.create(request)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): SupplierResponse = supplierService.get(id)
}
