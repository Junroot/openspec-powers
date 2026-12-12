package com.example.catalog.reporting.legacy

import com.example.catalog.order.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

class LegacyOrderReport {

    fun render(orders: List<Order>): String {
        val format = SimpleDateFormat("yyyy/MM/dd")
        format.timeZone = TimeZone.getTimeZone("UTC")
        return buildString {
            for (order in orders) {
                append(format.format(Date.from(order.createdAt)))
                append(' ').append(order.id)
                append(' ').append(order.amountWon)
                append('\n')
            }
        }
    }
}
