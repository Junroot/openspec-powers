package com.example.catalog.customer

data class CustomerResponse(val id: Long, val name: String, val email: String, val zone: String?) {
    companion object {
        fun from(customer: Customer) =
            CustomerResponse(customer.id!!, customer.name, customer.email, customer.zone)
    }
}
