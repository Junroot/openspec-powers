package com.example.catalog.shipping;

import com.example.catalog.common.time.DateTimeUtils;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShippingReminderService {

    private static final Logger log = LoggerFactory.getLogger(ShippingReminderService.class);
    private static final Duration REMINDER_AFTER = Duration.ofDays(3);

    private final ShippingNoticeRepository noticeRepository;

    public ShippingReminderService(ShippingNoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    @Transactional
    public int sendDue() {
        Instant now = Instant.now();
        int sent = 0;
        for (ShippingNotice notice : noticeRepository.findByReminderSentAtIsNullAndShippedAtBefore(now.minus(REMINDER_AFTER))) {
            String shippedOn = DateTimeUtils.formatForZone(
                    notice.getShippedAt(), DateTimeUtils.zoneOrUtc(notice.getCustomerZone()));
            log.info("Reminder for order {}: shipped via {} on {}", notice.getOrderId(), notice.getCarrier(), shippedOn);
            notice.markReminderSent(now);
            noticeRepository.save(notice);
            sent++;
        }
        return sent;
    }
}
