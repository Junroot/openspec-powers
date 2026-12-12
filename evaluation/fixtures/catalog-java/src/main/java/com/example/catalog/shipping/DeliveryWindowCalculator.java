package com.example.catalog.shipping;

import com.example.catalog.common.time.DateTimeUtils;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.springframework.stereotype.Component;

@Component
public class DeliveryWindowCalculator {

    public DeliveryWindow windowFor(ShippingNotice notice) {
        ZoneId zone = DateTimeUtils.zoneOrUtc(notice.getCustomerZone());
        int minDays = "EXPRESS".equalsIgnoreCase(notice.getCarrier()) ? 1 : 3;
        Instant earliest = notice.getShippedAt().plus(Duration.ofDays(minDays));
        Instant latest = notice.getShippedAt().plus(Duration.ofDays(minDays + 2L));
        return new DeliveryWindow(
                DateTimeUtils.formatForZone(earliest, zone),
                DateTimeUtils.formatForZone(latest, zone));
    }
}
