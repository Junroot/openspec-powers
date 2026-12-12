package com.example.catalog.common.time

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object DateTimeUtils {
    private val MINUTE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun formatForZone(instant: Instant, zone: ZoneId): String =
        MINUTE_FORMAT.format(instant.atZone(zone))

    fun zoneOrUtc(zoneId: String?): ZoneId =
        if (zoneId.isNullOrBlank()) ZoneOffset.UTC else ZoneId.of(zoneId)
}
