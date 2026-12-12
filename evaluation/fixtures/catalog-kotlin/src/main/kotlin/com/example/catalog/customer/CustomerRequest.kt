package com.example.catalog.customer

data class CustomerRequest(val name: String, val email: String, val zone: String? = null)
