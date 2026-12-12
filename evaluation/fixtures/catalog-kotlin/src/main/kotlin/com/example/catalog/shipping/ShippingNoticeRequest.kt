package com.example.catalog.shipping

data class ShippingNoticeRequest(val orderId: Long, val carrier: String, val customerZone: String? = null)
