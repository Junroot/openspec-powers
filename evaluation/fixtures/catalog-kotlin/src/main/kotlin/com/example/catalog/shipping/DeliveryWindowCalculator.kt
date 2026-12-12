package com.example.catalog.shipping

import com.example.catalog.common.time.DateTimeUtils
import java.time.Duration
import org.springframework.stereotype.Component

@Component
class DeliveryWindowCalculator {

    fun windowFor(notice: ShippingNotice): DeliveryWindow {
        val zone = DateTimeUtils.zoneOrUtc(notice.customerZone)
        val minDays = if (notice.carrier.equals("EXPRESS", ignoreCase = true)) 1L else 3L
        val earliest = notice.shippedAt.plus(Duration.ofDays(minDays))
        val latest = notice.shippedAt.plus(Duration.ofDays(minDays + 2))
        return DeliveryWindow(
            DateTimeUtils.formatForZone(earliest, zone),
            DateTimeUtils.formatForZone(latest, zone),
        )
    }
}
