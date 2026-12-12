package com.example.catalog.inventory

import org.springframework.data.jpa.repository.JpaRepository

interface WarehouseRepository : JpaRepository<Warehouse, Long> {
    fun existsByCode(code: String): Boolean
}
