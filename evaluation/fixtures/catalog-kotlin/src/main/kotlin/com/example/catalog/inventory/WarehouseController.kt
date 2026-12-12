package com.example.catalog.inventory

import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/warehouses")
class WarehouseController(private val warehouseRepository: WarehouseRepository) {

    @GetMapping
    @Transactional(readOnly = true)
    fun list(): List<WarehouseResponse> = warehouseRepository.findAll().map(WarehouseResponse::from)

    @PostMapping
    @Transactional
    fun create(@RequestBody request: WarehouseRequest): WarehouseResponse {
        require(!warehouseRepository.existsByCode(request.code)) {
            "A warehouse with code ${request.code} already exists"
        }
        return WarehouseResponse.from(
            warehouseRepository.save(Warehouse(request.code, request.name, request.city)),
        )
    }
}
