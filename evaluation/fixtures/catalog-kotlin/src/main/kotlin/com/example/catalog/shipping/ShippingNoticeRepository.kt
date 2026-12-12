package com.example.catalog.shipping

import java.time.Instant
import org.springframework.data.jpa.repository.JpaRepository

interface ShippingNoticeRepository : JpaRepository<ShippingNotice, Long> {
    fun findByOrderId(orderId: Long): ShippingNotice?

    fun findByReminderSentAtIsNullAndShippedAtBefore(cutoff: Instant): List<ShippingNotice>
}
