package com.example.catalog.shipping;

import com.example.catalog.common.web.NotFoundException;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShippingNoticeService {

    private final ShippingNoticeRepository noticeRepository;
    private final DeliveryWindowCalculator windowCalculator;

    public ShippingNoticeService(ShippingNoticeRepository noticeRepository, DeliveryWindowCalculator windowCalculator) {
        this.noticeRepository = noticeRepository;
        this.windowCalculator = windowCalculator;
    }

    @Transactional
    public ShippingNoticeResponse register(ShippingNoticeRequest request) {
        ShippingNotice notice = noticeRepository.save(
                new ShippingNotice(request.orderId(), request.carrier(), Instant.now(), request.customerZone()));
        return toResponse(notice);
    }

    @Transactional(readOnly = true)
    public ShippingNoticeResponse getByOrder(long orderId) {
        ShippingNotice notice = noticeRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("Shipping notice for order", orderId));
        return toResponse(notice);
    }

    private ShippingNoticeResponse toResponse(ShippingNotice notice) {
        return ShippingNoticeResponse.from(notice, windowCalculator.windowFor(notice));
    }
}
