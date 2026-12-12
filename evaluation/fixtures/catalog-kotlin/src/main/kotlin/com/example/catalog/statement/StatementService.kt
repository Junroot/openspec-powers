package com.example.catalog.statement

import com.example.catalog.common.web.NotFoundException
import com.example.catalog.customer.CustomerOrderRepository
import com.example.catalog.customer.CustomerRepository
import com.example.catalog.order.Order
import com.example.catalog.order.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StatementService(
    private val customerRepository: CustomerRepository,
    private val customerOrderRepository: CustomerOrderRepository,
    private val orderRepository: OrderRepository,
) {

    @Transactional(readOnly = true)
    fun ordersOf(customerId: Long): List<Order> {
        if (!customerRepository.existsById(customerId)) {
            throw NotFoundException("Customer", customerId)
        }
        val orderIds = customerOrderRepository.findByCustomerId(customerId).map { it.orderId }
        return orderRepository.findAllById(orderIds).sortedBy { it.id }
    }
}
