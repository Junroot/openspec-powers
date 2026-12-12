package com.example.catalog.legacy

import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

class LegacyReportDates {
    fun today(): String {
        val format = SimpleDateFormat("yyyy/MM/dd")
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(Date())
    }
}
