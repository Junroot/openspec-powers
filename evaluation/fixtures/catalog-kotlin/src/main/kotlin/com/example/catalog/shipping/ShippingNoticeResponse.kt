package com.example.catalog.shipping

import com.example.catalog.common.time.DateTimeUtils

data class ShippingNoticeResponse(
    val orderId: Long,
    val carrier: String,
    val shippedAt: String,
    val window: DeliveryWindow,
) {
    companion object {
        fun from(notice: ShippingNotice, window: DeliveryWindow) = ShippingNoticeResponse(
            orderId = notice.orderId,
            carrier = notice.carrier,
            shippedAt = DateTimeUtils.formatForZone(notice.shippedAt, DateTimeUtils.zoneOrUtc(notice.customerZone)),
            window = window,
        )
    }
}
