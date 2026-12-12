package com.example.catalog.shipping;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShippingNoticeRepository extends JpaRepository<ShippingNotice, Long> {

    Optional<ShippingNotice> findByOrderId(Long orderId);

    List<ShippingNotice> findByReminderSentAtIsNullAndShippedAtBefore(Instant cutoff);
}
