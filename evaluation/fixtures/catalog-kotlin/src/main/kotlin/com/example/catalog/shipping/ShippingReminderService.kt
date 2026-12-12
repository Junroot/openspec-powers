package com.example.catalog.shipping

import com.example.catalog.common.time.DateTimeUtils
import java.time.Duration
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ShippingReminderService(private val noticeRepository: ShippingNoticeRepository) {

    private val log = LoggerFactory.getLogger(ShippingReminderService::class.java)

    @Transactional
    fun sendDue(): Int {
        val now = Instant.now()
        val due = noticeRepository.findByReminderSentAtIsNullAndShippedAtBefore(now.minus(REMINDER_AFTER))
        for (notice in due) {
            val shippedOn = DateTimeUtils.formatForZone(notice.shippedAt, DateTimeUtils.zoneOrUtc(notice.customerZone))
            log.info("Reminder for order {}: shipped via {} on {}", notice.orderId, notice.carrier, shippedOn)
            notice.reminderSentAt = now
            noticeRepository.save(notice)
        }
        return due.size
    }

    private companion object {
        val REMINDER_AFTER: Duration = Duration.ofDays(3)
    }
}
