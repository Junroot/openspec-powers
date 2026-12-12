package com.example.catalog.order

data class OrderRequest(val itemId: Long, val quantity: Int, val customerZone: String? = null)
