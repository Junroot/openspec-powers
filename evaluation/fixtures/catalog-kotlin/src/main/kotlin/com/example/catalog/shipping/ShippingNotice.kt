package com.example.catalog.shipping

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "shipping_notices")
class ShippingNotice(
    var orderId: Long,
    var carrier: String,
    var shippedAt: Instant,
    var customerZone: String? = null,
    var reminderSentAt: Instant? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
