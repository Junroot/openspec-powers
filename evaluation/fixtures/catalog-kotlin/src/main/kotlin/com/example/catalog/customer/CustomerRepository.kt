package com.example.catalog.customer

import org.springframework.data.jpa.repository.JpaRepository

interface CustomerRepository : JpaRepository<Customer, Long> {
    fun existsByEmail(email: String): Boolean
}
