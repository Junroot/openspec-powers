package com.example.catalog.shipping

import java.time.Instant
import java.time.temporal.ChronoUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class ShippingReminderServiceTest(
    @Autowired val noticeRepository: ShippingNoticeRepository,
    @Autowired val reminderService: ShippingReminderService,
) {

    @Test
    fun reminderIsSentOnceForOldNotices() {
        val old = noticeRepository.save(ShippingNotice(404L, "GROUND", Instant.now().minus(5, ChronoUnit.DAYS), "UTC"))

        reminderService.sendDue()

        assertThat(noticeRepository.findById(old.id!!).orElseThrow().reminderSentAt).isNotNull()
        assertThat(reminderService.sendDue()).isZero()
    }

    @Test
    fun recentNoticesAreLeftAlone() {
        val recent = noticeRepository.save(ShippingNotice(405L, "EXPRESS", Instant.now().minus(1, ChronoUnit.DAYS)))

        reminderService.sendDue()

        assertThat(noticeRepository.findById(recent.id!!).orElseThrow().reminderSentAt).isNull()
    }
}
