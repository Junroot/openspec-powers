package com.example.catalog.customer

import com.example.catalog.common.web.NotFoundException
import com.example.catalog.order.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomerOrderService(
    private val customerRepository: CustomerRepository,
    private val orderRepository: OrderRepository,
    private val customerOrderRepository: CustomerOrderRepository,
) {

    @Transactional
    fun attach(customerId: Long, orderId: Long): CustomerOrderResponse {
        if (!customerRepository.existsById(customerId)) throw NotFoundException("Customer", customerId)
        if (!orderRepository.existsById(orderId)) throw NotFoundException("Order", orderId)
        if (!customerOrderRepository.existsByCustomerIdAndOrderId(customerId, orderId)) {
            customerOrderRepository.save(CustomerOrder(customerId, orderId))
        }
        return CustomerOrderResponse(customerId, orderId)
    }
}
