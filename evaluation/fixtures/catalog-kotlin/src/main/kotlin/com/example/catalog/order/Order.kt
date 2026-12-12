package com.example.catalog.order

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "orders")
class Order(
    var itemId: Long,
    var quantity: Int,
    var amountWon: Long,
    var createdAt: Instant,
    var dueAt: Instant? = null,
    var customerZone: String? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
