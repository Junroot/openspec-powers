package com.example.catalog.supplier

import org.springframework.data.jpa.repository.JpaRepository

interface SupplierRepository : JpaRepository<Supplier, Long> {
    fun existsByName(name: String): Boolean
}
