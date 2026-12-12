package com.example.catalog.customer

import com.example.catalog.common.web.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomerService(private val customerRepository: CustomerRepository) {

    @Transactional
    fun create(request: CustomerRequest): CustomerResponse {
        require(!customerRepository.existsByEmail(request.email)) {
            "A customer with email ${request.email} already exists"
        }
        val saved = customerRepository.save(Customer(request.name, request.email, request.zone))
        return CustomerResponse.from(saved)
    }

    @Transactional(readOnly = true)
    fun get(id: Long): CustomerResponse =
        customerRepository.findById(id)
            .map(CustomerResponse::from)
            .orElseThrow { NotFoundException("Customer", id) }
}
