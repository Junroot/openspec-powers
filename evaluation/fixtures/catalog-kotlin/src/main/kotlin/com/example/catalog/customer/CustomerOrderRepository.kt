package com.example.catalog.customer

import org.springframework.data.jpa.repository.JpaRepository

interface CustomerOrderRepository : JpaRepository<CustomerOrder, Long> {
    fun findByCustomerId(customerId: Long): List<CustomerOrder>

    fun existsByCustomerIdAndOrderId(customerId: Long, orderId: Long): Boolean
}
